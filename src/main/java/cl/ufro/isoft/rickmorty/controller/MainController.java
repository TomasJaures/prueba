package cl.ufro.isoft.rickmorty.controller;

import org.springframework.web.bind.annotation.RestController;
import cl.ufro.isoft.rickmorty.service.MainService;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import cl.ufro.isoft.rickmorty.dto.desafio1.LostCharacterResponse;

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
}
