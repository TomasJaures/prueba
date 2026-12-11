package cl.ufro.isoft.rickmorty.service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;

import cl.ufro.isoft.rickmorty.client.RickandmortyApiClient;
import cl.ufro.isoft.rickmorty.dto.desafio1.LostCharacterResponse;
import cl.ufro.isoft.rickmorty.dto.desafio4.ApiEpisodePage;
import cl.ufro.isoft.rickmorty.dto.desafio4.SeasonEpisodeResponse;

@Service
public class MainService {

    private static final String EPISODES_BY_SEASON = "/episode?episode={code}";

    private final RickandmortyApiClient apiClient;
    private final Map<Integer, List<SeasonEpisodeResponse>> seasonCache = new ConcurrentHashMap<>();

    public MainService(RickandmortyApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public List<LostCharacterResponse> getLostCharacters() {
        // TODO: implementar
        throw new UnsupportedOperationException("No implementado");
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
}
