package be.kdg.ip.platform_service_backend.games.api;

import be.kdg.ip.platform_service_backend.games.api.dto.GameDto;
import be.kdg.ip.platform_service_backend.games.application.GameService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/games")
public class GameRestController {
    private final GameService gameService;

    public GameRestController(GameService gameService) {
        this.gameService = gameService;
    }

    @GetMapping
    public ResponseEntity<List<GameDto>> getAllGames(){
        List<GameDto> games = gameService.findAllGames().stream().map(GameDto::from).toList();
        return ResponseEntity.ok(games);
    }
}
