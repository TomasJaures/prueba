package cl.ufro.isoft.rickmorty.service;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import cl.ufro.isoft.rickmorty.client.RickandmortyApiClient;
import cl.ufro.isoft.rickmorty.dto.desafio1.LostCharacterResponse;
import cl.ufro.isoft.rickmorty.dto.desafio3.CharacterApiResponse;
import cl.ufro.isoft.rickmorty.dto.desafio3.EstadoResidentes;
import cl.ufro.isoft.rickmorty.dto.desafio3.LocationApiResponse;
import cl.ufro.isoft.rickmorty.dto.desafio3.LocationCensusResponse;
import cl.ufro.isoft.rickmorty.exception.NotFoundException;

@Service
public class MainService {

    private final RickandmortyApiClient apiClient;

    public MainService(RickandmortyApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public List<LostCharacterResponse> getLostCharacters() {
        // TODO: implementar
        throw new UnsupportedOperationException("No implementado");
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
