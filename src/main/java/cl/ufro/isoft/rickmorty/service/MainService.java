package cl.ufro.isoft.rickmorty.service;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import cl.ufro.isoft.rickmorty.client.RickandmortyApiClient;
import cl.ufro.isoft.rickmorty.dto.desafio1.LostCharacterResponse;
import cl.ufro.isoft.rickmorty.dto.desafio1.CharacterApiResponse;

@Service
public class MainService {

    private static final int MIN_ID = 1;
    private static final int MAX_ID = 100;

    private final RickandmortyApiClient apiClient;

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
}
