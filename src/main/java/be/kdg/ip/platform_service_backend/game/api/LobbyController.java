package be.kdg.ip.platform_service_backend.game.api;

import be.kdg.ip.platform_service_backend.game.api.dto.LobbyDto;
import be.kdg.ip.platform_service_backend.game.api.request.CreateLobbyRequest;
import be.kdg.ip.platform_service_backend.game.api.response.ActiveLobbyResponse;
import be.kdg.ip.platform_service_backend.game.application.LobbyService;
import be.kdg.ip.platform_service_backend.game.domain.lobby.Lobby;
import be.kdg.ip.platform_service_backend.game.domain.lobby.LobbyId;
import be.kdg.ip.platform_service_backend.shared.domain.GameId;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/lobby")
public class LobbyController {

    private final LobbyService lobbyService;

    public LobbyController(LobbyService lobbyService) {
        this.lobbyService = lobbyService;
    }

    @GetMapping("/{lobbyId}")
    public ResponseEntity<LobbyDto> getLobby(@PathVariable UUID lobbyId, Authentication authentication) {
        Jwt jwt = (Jwt) authentication.getPrincipal();
        UUID playerId = UUID.fromString(jwt.getSubject());
        Lobby lobby = lobbyService.findById(new LobbyId(lobbyId), new PlayerId(playerId));
        return ResponseEntity.ok(LobbyDto.from(lobby));
    }

    @GetMapping("/get-open")
    public ResponseEntity<List<ActiveLobbyResponse>> getJoinableLobbiesForGame(@RequestParam UUID gameId) {
        List<ActiveLobbyResponse> lobbies = lobbyService.findJoinableLobbiesForGame(new GameId(gameId))
                .stream().map(ActiveLobbyResponse::from).toList();
        return ResponseEntity.ok(lobbies);
    }

    @PostMapping("/create")
    public ResponseEntity<LobbyDto> createLobby(
            @RequestBody @Valid CreateLobbyRequest request, Authentication authentication
    ) {
        Jwt jwt = (Jwt) authentication.getPrincipal();
        UUID playerId = UUID.fromString(jwt.getSubject());
        String username = jwt.getClaimAsString("preferred_username");
        Lobby created = lobbyService.create(new GameId(request.gameId()), new PlayerId(playerId), username);
        return ResponseEntity.created(ServletUriComponentsBuilder
                .fromCurrentRequestUri()
                .replacePath("/api/lobby/{id}")
                .buildAndExpand(created.getId().id())
                .toUri()
        ).body(LobbyDto.from(created));
    }

    @PostMapping("/{lobbyId}/join")
    public ResponseEntity<LobbyDto> joinLobby(@PathVariable UUID lobbyId, Authentication authentication) {
        Jwt jwt = (Jwt) authentication.getPrincipal();
        UUID playerId = UUID.fromString(jwt.getSubject());
        String username = jwt.getClaimAsString("preferred_username");
        Lobby lobby = lobbyService.join(new LobbyId(lobbyId), new PlayerId(playerId), username);
        return ResponseEntity.ok(LobbyDto.from(lobby));
    }

    @PostMapping("/{lobbyId}/leave")
    public ResponseEntity<LobbyDto> leaveLobby(@PathVariable UUID lobbyId, Authentication authentication) {
        Jwt jwt = (Jwt) authentication.getPrincipal();
        UUID playerId = UUID.fromString(jwt.getSubject());
        Lobby lobby = lobbyService.leave(new LobbyId(lobbyId), new PlayerId(playerId));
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

    @PostMapping("/{lobbyId}/start")
    public ResponseEntity<LobbyDto> startSession(@PathVariable UUID lobbyId, Authentication authentication) {
        Jwt jwt = (Jwt) authentication.getPrincipal();
        UUID playerId = UUID.fromString(jwt.getSubject());
        Lobby lobby = lobbyService.startGameSession(new LobbyId(lobbyId), new PlayerId(playerId));
        return ResponseEntity.ok(LobbyDto.from(lobby));
    }

    @GetMapping("/active")
    public ResponseEntity<String> findActiveLobbyForCurrentPlayer(Authentication authentication) {
        Jwt jwt = (Jwt) authentication.getPrincipal();
        UUID playerId = UUID.fromString(jwt.getSubject());
        LobbyId lobbyId = lobbyService.findActiveLobby(new PlayerId(playerId));
        if (lobbyId == null) return ResponseEntity.noContent().build();
        return ResponseEntity.ok(lobbyId.id().toString());
    }
}
