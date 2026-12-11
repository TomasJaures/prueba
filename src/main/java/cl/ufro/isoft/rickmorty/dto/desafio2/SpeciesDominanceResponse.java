package cl.ufro.isoft.rickmorty.dto.desafio2;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

@JsonPropertyOrder({"especie", "total_personajes", "personaje_mas_frecuente"})
public record SpeciesDominanceResponse(
        @JsonProperty("especie") String especie,
        @JsonProperty("total_personajes") Integer totalPersonajes,
        @JsonProperty("personaje_mas_frecuente") PersonajeMasFrecuente personajeMasFrecuente
) {
    @JsonPropertyOrder({"id", "nombre", "episodios"})
    public record PersonajeMasFrecuente(
            @JsonProperty("id") Integer id,
            @JsonProperty("nombre") String nombre,
            @JsonProperty("episodios") Integer episodios
    ) {
    }
}
