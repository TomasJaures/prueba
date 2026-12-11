package cl.ufro.isoft.rickmorty.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;

import cl.ufro.isoft.rickmorty.client.RickandmortyApiClient;
import cl.ufro.isoft.rickmorty.dto.desafio1.CharacterApiResponse;
import cl.ufro.isoft.rickmorty.dto.desafio1.LostCharacterResponse;
import cl.ufro.isoft.rickmorty.dto.desafio2.ApiCharacter;
import cl.ufro.isoft.rickmorty.dto.desafio2.ApiCharacterPage;
import cl.ufro.isoft.rickmorty.dto.desafio2.SpeciesDominanceResponse;
import cl.ufro.isoft.rickmorty.dto.desafio3.EstadoResidentes;
import cl.ufro.isoft.rickmorty.dto.desafio3.LocationApiResponse;
import cl.ufro.isoft.rickmorty.dto.desafio3.LocationCensusResponse;
import cl.ufro.isoft.rickmorty.dto.desafio4.ApiEpisodePage;
import cl.ufro.isoft.rickmorty.dto.desafio4.SeasonEpisodeResponse;
import cl.ufro.isoft.rickmorty.exception.NotFoundException;

@Service
public class MainService {

    // Desafío 1
    private static final int MIN_ID = 1;
    private static final int MAX_ID = 100;

    // Desafío 2
    private static final String CHARACTERS_BY_SPECIES = "/character/?species={species}&page={page}";

    // Desafío 4
    private static final String EPISODES_BY_SEASON = "/episode?episode={code}";

    private final RickandmortyApiClient apiClient;
    private final Map<String, List<ApiCharacter>> speciesCache = new ConcurrentHashMap<>();
    private final Map<Integer, List<SeasonEpisodeResponse>> seasonCache = new ConcurrentHashMap<>();

    public MainService(RickandmortyApiClient apiClient) {
        this.apiClient = apiClient;
    }

    /**
     * Desafío 1: personajes con ID 1..100 cuyo status es "unknown" y species es "Alien".
     */
    public List<LostCharacterResponse> getLostCharacters() {
        // La API acepta varios IDs separados por coma: /character/1,2,3 -> devuelve un arreglo
        String ids = IntStream.rangeClosed(MIN_ID, MAX_ID)
                .mapToObj(String::valueOf)
                .collect(Collectors.joining(","));

        List<CharacterApiResponse> characters = apiClient.get("/character/{ids}",
                new ParameterizedTypeReference<List<CharacterApiResponse>>() {}, ids);

        if (characters == null) {
            return List.of();
        }

        return characters.stream()
                .filter(c -> "unknown".equalsIgnoreCase(c.status()))
                .filter(c -> "Alien".equalsIgnoreCase(c.species()))
                .sorted(Comparator.comparing(CharacterApiResponse::id))
                .map(this::toLostCharacter)
                .toList();
    }

    private LostCharacterResponse toLostCharacter(CharacterApiResponse c) {
        String location = c.location() != null ? c.location().name() : null;
        int episodes = c.episode() != null ? c.episode().size() : 0;
        return new LostCharacterResponse(c.id(), c.name(), c.gender(), location, episodes);
    }

    /**
     * Episodios de una temporada (1 al 5). Devuelve Optional.empty() si la temporada no existe.
     * Cada temporada cabe en una página de la API, por lo que se consulta una sola vez.
     */
    public Optional<List<SeasonEpisodeResponse>> getEpisodesBySeason(String season) {
        if (!season.matches("[1-5]")) {
            return Optional.empty();
        }
        int number = Integer.parseInt(season);
        return Optional.of(seasonCache.computeIfAbsent(number, this::fetchSeason));
    }

    private List<SeasonEpisodeResponse> fetchSeason(int season) {
        String code = String.format("S%02d", season);
        return apiClient.find(EPISODES_BY_SEASON, ApiEpisodePage.class, code)
                .map(ApiEpisodePage::results)
                .orElse(List.of())
                .stream()
                .map(e -> new SeasonEpisodeResponse(
                        e.episode(), e.name(), e.airDate(), e.characters().size()))
                .toList();
    }

    public SpeciesDominanceResponse getSpeciesDominance(String species) {
        List<ApiCharacter> characters = speciesCache
                .computeIfAbsent(species.toLowerCase(), key -> fetchCharactersBySpecies(species)).stream()
                .filter(c -> species.equalsIgnoreCase(c.species()))
                .toList();

        SpeciesDominanceResponse.PersonajeMasFrecuente masFrecuente = characters.stream()
                .min(Comparator.comparingInt((ApiCharacter c) -> c.episode().size()).reversed()
                        .thenComparingInt(ApiCharacter::id))
                .map(c -> new SpeciesDominanceResponse.PersonajeMasFrecuente(
                        c.id(), c.name(), c.episode().size()))
                .orElse(null);

        return new SpeciesDominanceResponse(species, characters.size(), masFrecuente);
    }

    /**
     * Obtiene todas las páginas de /character/?species={species}. La primera página indica
     * cuántas hay; el resto se pide una sola vez cada una, en paralelo.
     */
    private List<ApiCharacter> fetchCharactersBySpecies(String species) {
        ApiCharacterPage firstPage = withRetry(() -> apiClient
                .find(CHARACTERS_BY_SPECIES, ApiCharacterPage.class, species, 1)
                .orElse(null));
        if (firstPage == null || firstPage.results() == null) {
            return List.of();
        }

        List<ApiCharacter> characters = new ArrayList<>(firstPage.results());
        int pages = firstPage.info().pages();
        List<Integer> remainingPages = IntStream.rangeClosed(2, pages).boxed().toList();

        apiClient.parallel(remainingPages,
                        page -> withRetry(() -> apiClient.get(CHARACTERS_BY_SPECIES, ApiCharacterPage.class, species, page)))
                .forEach(page -> characters.addAll(page.results()));

        return characters;
    }

    /**
     * Reintenta la petición si la API responde 429 (límite de peticiones), esperando cada vez más.
     */
    private <T> T withRetry(java.util.function.Supplier<T> request) {
        int maxAttempts = 5;
        for (int attempt = 1; ; attempt++) {
            try {
                return request.get();
            } catch (HttpClientErrorException.TooManyRequests e) {
                if (attempt == maxAttempts) {
                    throw e;
                }
                try {
                    Thread.sleep(1000L * attempt);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw e;
                }
            }
        }
    }

    //Desafio3
    public LocationCensusResponse getLocationCensus(Long id) {
        LocationApiResponse location = apiClient.find("/location/{id}", LocationApiResponse.class, id)
                .orElseThrow(() -> new NotFoundException("Ubicación '" + id + "' no encontrada"));

        List<CharacterApiResponse> residents = getCharacters(extractIds(location.residents()));

        Map<String, Long> byStatus = residents.stream()
                .collect(Collectors.groupingBy(CharacterApiResponse::status, Collectors.counting()));

        EstadoResidentes estado = new EstadoResidentes(
                byStatus.getOrDefault("Alive", 0L).intValue(),
                byStatus.getOrDefault("Dead", 0L).intValue(),
                byStatus.getOrDefault("unknown", 0L).intValue());

        return new LocationCensusResponse(location.id(), location.name(), location.type(),
                location.dimension(), residents.size(), estado);
    }

    private List<CharacterApiResponse> getCharacters(List<String> ids) {
        if (ids.isEmpty()) {
            return List.of();
        }
        if (ids.size() == 1) {
            return List.of(apiClient.get("/character/{id}", CharacterApiResponse.class, ids.get(0)));
        }
        List<CharacterApiResponse> characters = apiClient.get("/character/{ids}",
                new ParameterizedTypeReference<List<CharacterApiResponse>>() {}, String.join(",", ids));
        return characters != null ? characters : List.of();
    }

    /**
     * Convierte URLs como https://rickandmortyapi.com/api/character/38 en sus IDs ("38").
     */
    private List<String> extractIds(List<String> urls) {
        if (urls == null) {
            return List.of();
        }
        return urls.stream()
                .map(url -> url.substring(url.lastIndexOf('/') + 1))
                .filter(Predicate.not(String::isBlank))
                .toList();
    }
}
