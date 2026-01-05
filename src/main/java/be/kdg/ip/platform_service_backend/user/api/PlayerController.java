package be.kdg.ip.platform_service_backend.user.api;

import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import be.kdg.ip.platform_service_backend.user.api.dto.NotificationSettingDto;
import be.kdg.ip.platform_service_backend.user.api.dto.PlayerDto;
import be.kdg.ip.platform_service_backend.user.api.dto.UpdateNotificationDto;
import be.kdg.ip.platform_service_backend.user.api.request.UpdatePlayerProfileRequest;
import be.kdg.ip.platform_service_backend.user.api.response.PlayerStatsResponse;
import be.kdg.ip.platform_service_backend.user.application.PlayerService;
import be.kdg.ip.platform_service_backend.user.domain.player.Player;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/players")
public class PlayerController {

    private final PlayerService playerService;

    public PlayerController(PlayerService playerService) {
        this.playerService = playerService;
    }

    @GetMapping
    public ResponseEntity<PlayerDto> getPlayer(Authentication authentication) {
        Jwt jwt = (Jwt) authentication.getPrincipal();
        UUID playerId = UUID.fromString(jwt.getSubject());
        Player player = playerService.findById(new PlayerId(playerId));
        return ResponseEntity.ok(PlayerDto.from(player));
    }

    @GetMapping("/{playerId}")
    public ResponseEntity<PlayerDto> getOtherPlayer(@PathVariable UUID playerId) {
        Player player = playerService.findOtherPlayer(new PlayerId(playerId));
        return ResponseEntity.ok(PlayerDto.from(player));
    }

    @PatchMapping
    public ResponseEntity<PlayerDto> updatePlayerProfile(
            @RequestBody UpdatePlayerProfileRequest request, Authentication authentication
    ) {
        Jwt jwt = (Jwt) authentication.getPrincipal();
        UUID playerId = UUID.fromString(jwt.getSubject());
        Player player = playerService.updatePlayerProfile(
                new PlayerId(playerId), request.birthDate(), request.country(), request.gender()
        );
        return ResponseEntity.ok(PlayerDto.from(player));
    }

    @GetMapping("/stats")
    public ResponseEntity<PlayerStatsResponse> getPlayerStats(Authentication authentication) {
        Jwt jwt = (Jwt) authentication.getPrincipal();
        UUID playerId = UUID.fromString(jwt.getSubject());
        PlayerStatsResponse stats = playerService.getStats(new PlayerId(playerId));
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/me/notifications")
    public ResponseEntity<NotificationSettingDto> getMyNotifications(Authentication authentication) {
        Jwt jwt = (Jwt) authentication.getPrincipal();
        UUID playerId = UUID.fromString(jwt.getSubject());
        return ResponseEntity.ok(playerService.getNotificationsFromPlayer(new PlayerId(playerId)));
    }

    @PatchMapping("/me/notificationsUpdate")
    public ResponseEntity<NotificationSettingDto> updateMyNotifications(
            @RequestBody UpdateNotificationDto request, Authentication authentication
    ) {
        Jwt jwt = (Jwt) authentication.getPrincipal();
        UUID playerId = UUID.fromString(jwt.getSubject());
        return ResponseEntity.ok(playerService.updateNotifications(new PlayerId(playerId), request));
    }
}
