package cl.ufro.isoft.rickmorty.dto.desafio4;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ApiEpisode(
        Integer id,
        String name,
        @JsonProperty("air_date") String airDate,
        String episode,
        List<String> characters
) {
}
