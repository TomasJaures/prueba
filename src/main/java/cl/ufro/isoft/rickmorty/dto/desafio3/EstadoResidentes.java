package cl.ufro.isoft.rickmorty.dto.desafio3;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record EstadoResidentes(
        @JsonProperty("Alive") Integer alive,
        @JsonProperty("Dead") Integer dead,
        @JsonProperty("unknown") Integer unknown
) {
}
