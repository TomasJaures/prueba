package cl.ufro.isoft.rickmorty.dto.desafio2;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ApiCharacter(
        Integer id,
        String name,
        String species,
        List<String> episode
) {
}
