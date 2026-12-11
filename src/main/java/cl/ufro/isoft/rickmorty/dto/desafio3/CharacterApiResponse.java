package cl.ufro.isoft.rickmorty.dto.desafio3;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Personaje tal como lo entrega la Rick and Morty API (GET /character/{id}).
 * Solo se mapean los campos necesarios.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record CharacterApiResponse(
        Integer id,
        String name,
        String status
) {
}
