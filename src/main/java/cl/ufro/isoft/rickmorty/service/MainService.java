package cl.ufro.isoft.rickmorty.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.IntStream;

import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;

import cl.ufro.isoft.rickmorty.client.RickandmortyApiClient;
import cl.ufro.isoft.rickmorty.dto.desafio1.LostCharacterResponse;
import cl.ufro.isoft.rickmorty.dto.desafio2.ApiCharacter;
import cl.ufro.isoft.rickmorty.dto.desafio2.ApiCharacterPage;
import cl.ufro.isoft.rickmorty.dto.desafio2.SpeciesDominanceResponse;

@Service
public class MainService {

    private static final String CHARACTERS_BY_SPECIES = "/character/?species={species}&page={page}";

    private final RickandmortyApiClient apiClient;
    private final Map<String, List<ApiCharacter>> speciesCache = new ConcurrentHashMap<>();

    public MainService(RickandmortyApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public List<LostCharacterResponse> getLostCharacters() {
        // TODO: implementar
        throw new UnsupportedOperationException("No implementado");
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
}
