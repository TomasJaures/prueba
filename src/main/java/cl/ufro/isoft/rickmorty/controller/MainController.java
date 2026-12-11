package cl.ufro.isoft.rickmorty.controller;

import org.springframework.web.bind.annotation.RestController;
import cl.ufro.isoft.rickmorty.service.MainService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import cl.ufro.isoft.rickmorty.dto.desafio1.LostCharacterResponse;
import cl.ufro.isoft.rickmorty.dto.desafio2.SpeciesDominanceResponse;
import cl.ufro.isoft.rickmorty.dto.desafio3.LocationCensusResponse;
import cl.ufro.isoft.rickmorty.dto.desafio4.ErrorResponse;

@RestController
public class MainController {

    private final MainService mainService;

    public MainController(MainService mainService) {
        this.mainService = mainService;
    }

    @GetMapping("/characters/lost")
    public ResponseEntity<List<LostCharacterResponse>> getLostCharacters() {
        return ResponseEntity.ok(mainService.getLostCharacters());
    }

    @GetMapping("/characters/species-dominance/{species}")
    public ResponseEntity<SpeciesDominanceResponse> getSpeciesDominance(@PathVariable String species) {
        return ResponseEntity.ok(mainService.getSpeciesDominance(species));
    }

    @GetMapping("/locations/{id}/census")
    public ResponseEntity<LocationCensusResponse> getLocationCensus(@PathVariable Long id) {
        return ResponseEntity.ok(mainService.getLocationCensus(id));
    }

    @GetMapping("/episodes/season/{season}")
    public ResponseEntity<?> getEpisodesBySeason(@PathVariable String season) {
        return mainService.getEpisodesBySeason(season)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorResponse(
                        "Temporada '" + season + "' no encontrada. Temporadas válidas: 1, 2, 3, 4, 5")));
    }
}
