package be.kdg.ip.platform_service_backend.game.api;

import be.kdg.ip.platform_service_backend.game.api.dto.LobbyDto;
import be.kdg.ip.platform_service_backend.game.api.request.StartLobbyRequest;
import be.kdg.ip.platform_service_backend.game.application.LobbyService;
import be.kdg.ip.platform_service_backend.game.domain.game.GameId;
import be.kdg.ip.platform_service_backend.game.domain.lobby.Lobby;
import be.kdg.ip.platform_service_backend.game.domain.lobby.LobbyId;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.UUID;

@RestController
@RequestMapping("/api/lobby")
public class LobbyController {

    private final LobbyService lobbyService;

    public LobbyController(LobbyService lobbyService) {
        this.lobbyService = lobbyService;
    }

    @GetMapping("/{lobbyId}")
    public ResponseEntity<LobbyDto> getLobby(@PathVariable UUID lobbyId) {
        Lobby lobby = lobbyService.getLobby(new LobbyId(lobbyId));
        return ResponseEntity.ok(LobbyDto.from(lobby));
    }

    @PostMapping("/create")
    public ResponseEntity<LobbyDto> startLobby(@RequestBody @Valid StartLobbyRequest request, Authentication authentication) {
        Jwt jwt = (Jwt) authentication.getPrincipal();
        UUID playerId = UUID.fromString(jwt.getSubject());
        Lobby created = lobbyService.start(new GameId(request.gameId()), new PlayerId(playerId));
        return ResponseEntity.created(ServletUriComponentsBuilder
                        .fromCurrentRequest()
                        .path("/" + created.getId().id()).build().toUri())
                .body(LobbyDto.from(created));
    }

    @PostMapping("/{lobbyId}/join")
    public ResponseEntity<LobbyDto> joinLobby(@PathVariable UUID lobbyId, Authentication authentication) {
        Jwt jwt = (Jwt) authentication.getPrincipal();
        UUID playerId = UUID.fromString(jwt.getSubject());
        Lobby lobby = lobbyService.join(new LobbyId(lobbyId), new PlayerId(playerId));
        return ResponseEntity.ok(LobbyDto.from(lobby));
    }

    @PostMapping("/{lobbyId}/leave")
    public ResponseEntity<LobbyDto> leaveLobby(@PathVariable UUID lobbyId, Authentication authentication) {
        Jwt jwt = (Jwt) authentication.getPrincipal();
        UUID playerId = UUID.fromString(jwt.getSubject());
        Lobby lobby = lobbyService.leave(new LobbyId(lobbyId), new PlayerId(playerId));
        return ResponseEntity.ok(LobbyDto.from(lobby));
    }

    @PostMapping("/{lobbyId}/start")
    public ResponseEntity<LobbyDto> startSession(@PathVariable UUID lobbyId, Authentication authentication) {
        Jwt jwt = (Jwt) authentication.getPrincipal();
        UUID playerId = UUID.fromString(jwt.getSubject());
        Lobby lobby = lobbyService.startSession(new LobbyId(lobbyId), new PlayerId(playerId));
        return ResponseEntity.ok(LobbyDto.from(lobby));
    }

    @PatchMapping("/{lobbyId}/open-matchmaking")
    public ResponseEntity<LobbyDto> openMatchmaking(@PathVariable UUID lobbyId, Authentication authentication) {
        Jwt jwt = (Jwt) authentication.getPrincipal();
        UUID playerId = UUID.fromString(jwt.getSubject());
        Lobby lobby = lobbyService.openMatchmaking(new LobbyId(lobbyId), new PlayerId(playerId));
        return ResponseEntity.ok(LobbyDto.from(lobby));
    }

    @PatchMapping("/{lobbyId}/close-matchmaking")
    public ResponseEntity<LobbyDto> closeMatchmaking(@PathVariable UUID lobbyId, Authentication authentication) {
        Jwt jwt = (Jwt) authentication.getPrincipal();
        UUID playerId = UUID.fromString(jwt.getSubject());
        Lobby lobby = lobbyService.closeMatchmaking(new LobbyId(lobbyId), new PlayerId(playerId));
        return ResponseEntity.ok(LobbyDto.from(lobby));
    }
}
