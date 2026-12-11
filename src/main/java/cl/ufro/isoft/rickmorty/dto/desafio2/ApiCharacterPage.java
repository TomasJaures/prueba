package cl.ufro.isoft.rickmorty.dto.desafio2;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ApiCharacterPage(
        Info info,
        List<ApiCharacter> results
) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Info(Integer count, Integer pages) {
    }
}
