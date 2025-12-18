package be.kdg.ip.platform_service_backend.user.api;

import be.kdg.ip.platform_service_backend.user.api.dto.PlayerProfileDto;
import be.kdg.ip.platform_service_backend.user.application.PlayerProfileService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/me/profile")
public class PlayerProfileRestController {
    private final PlayerProfileService playerProfileService;

    public PlayerProfileRestController(PlayerProfileService playerProfileService) {
        this.playerProfileService = playerProfileService;
    }

    @GetMapping("/me")
    public ResponseEntity<PlayerProfileDto> getProfile(
            @AuthenticationPrincipal Jwt jwt
    ) {
        PlayerProfileDto profile = playerProfileService.getProfileForAuthenticatedPlayer(jwt);
        return ResponseEntity.ok(profile);
    }

    @PatchMapping("/me/updateProfile")
    public ResponseEntity<Void> updateProfile(
            @AuthenticationPrincipal Jwt jwt,
            @RequestBody PlayerProfileDto dto
    ) {
        playerProfileService.updateProfileForAuthenticatedPlayer(jwt, dto);
        return ResponseEntity.noContent().build();
    }
}
