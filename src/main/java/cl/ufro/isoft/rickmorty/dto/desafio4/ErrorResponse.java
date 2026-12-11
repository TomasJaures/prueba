package cl.ufro.isoft.rickmorty.dto.desafio4;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ErrorResponse(
        @JsonProperty("error") String error
) {
}
