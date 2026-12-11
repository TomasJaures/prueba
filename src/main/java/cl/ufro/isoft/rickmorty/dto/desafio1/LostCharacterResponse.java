package cl.ufro.isoft.rickmorty.dto.desafio1;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record LostCharacterResponse(
        @JsonProperty("id") Integer id,
        @JsonProperty("nombre") String nombre,
        @JsonProperty("genero") String genero,
        @JsonProperty("ubicacion_actual") String ubicacionActual,
        @JsonProperty("episodios") Integer episodios
) {
}
