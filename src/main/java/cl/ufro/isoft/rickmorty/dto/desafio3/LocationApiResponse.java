package cl.ufro.isoft.rickmorty.dto.desafio3;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Ubicación tal como la entrega la Rick and Morty API (GET /location/{id}).
 * residents es una lista de URLs de personajes.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record LocationApiResponse(
        Integer id,
        String name,
        String type,
        String dimension,
        List<String> residents
) {
}
