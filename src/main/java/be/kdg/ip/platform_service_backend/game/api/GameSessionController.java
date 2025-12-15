package be.kdg.ip.platform_service_backend.game.api;

import be.kdg.ip.platform_service_backend.game.api.response.GameSessionUrlResponse;
import be.kdg.ip.platform_service_backend.game.application.GameSessionService;
import be.kdg.ip.platform_service_backend.game.domain.session.GameSession;
import be.kdg.ip.platform_service_backend.game.domain.session.GameSessionId;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/game-sessions")
public class GameSessionController {
    private final GameSessionService gameSessionService;

    public GameSessionController(GameSessionService gameSessionService) {
        this.gameSessionService = gameSessionService;
    }

    @GetMapping("/{gameSessionId}")
    public ResponseEntity<GameSessionUrlResponse> getGameUrl(@PathVariable UUID gameSessionId, Authentication authentication) {
        Jwt jwt = (Jwt) authentication.getPrincipal();
        UUID playerId = UUID.fromString(jwt.getSubject());
        GameSession gameSession = gameSessionService.getGameUrl(new GameSessionId(gameSessionId), new PlayerId(playerId));
        return ResponseEntity.ok(new GameSessionUrlResponse(gameSession.getGameUrl()));
    }
}
