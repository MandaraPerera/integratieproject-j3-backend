package be.kdg.ip.platform_service_backend.game.api;

import be.kdg.ip.platform_service_backend.game.api.dto.GameDto;
import be.kdg.ip.platform_service_backend.game.api.response.GamePreviewResponse;
import be.kdg.ip.platform_service_backend.game.application.GameService;
import be.kdg.ip.platform_service_backend.game.domain.game.Game;
import be.kdg.ip.platform_service_backend.game.domain.game.GameId;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/games")
public class GameController {
    private final GameService gameService;

    public GameController(GameService gameService) {
        this.gameService = gameService;
    }

    @GetMapping("/{gameId}")
    public ResponseEntity<GameDto> getGame(@PathVariable UUID gameId){
        Game game = gameService.findById(new GameId(gameId));
        return ResponseEntity.ok(GameDto.from(game));
    }

    @GetMapping("/active")
    public ResponseEntity<List<GamePreviewResponse>> getActiveGames(){
        List<GamePreviewResponse> games = gameService.findActiveGames().stream().map(GamePreviewResponse::from).toList();
        return ResponseEntity.ok(games);
    }
}