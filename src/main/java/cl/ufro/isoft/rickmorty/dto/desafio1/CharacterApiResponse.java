package cl.ufro.isoft.rickmorty.dto.desafio1;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Personaje tal como lo entrega la Rick and Morty API (GET /character/{id}).
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record CharacterApiResponse(
        Integer id,
        String name,
        String status,
        String species,
        String gender,
        LocationRef location,
        List<String> episode
) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record LocationRef(String name, String url) {
    }
}
