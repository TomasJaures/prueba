package cl.ufro.isoft.rickmorty.dto.desafio3;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record LocationCensusResponse(
        @JsonProperty("id") Integer id,
        @JsonProperty("nombre") String nombre,
        @JsonProperty("tipo") String tipo,
        @JsonProperty("dimension") String dimension,
        @JsonProperty("total_residentes") Integer totalResidentes,
        @JsonProperty("estado_residentes") EstadoResidentes estadoResidentes
) {
}
