package cl.ufro.isoft.rickmorty.dto.desafio4;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

@JsonPropertyOrder({"codigo", "nombre", "fecha_emision", "total_personajes"})
public record SeasonEpisodeResponse(
        @JsonProperty("codigo") String codigo,
        @JsonProperty("nombre") String nombre,
        @JsonProperty("fecha_emision") String fechaEmision,
        @JsonProperty("total_personajes") Integer totalPersonajes
) {
}
