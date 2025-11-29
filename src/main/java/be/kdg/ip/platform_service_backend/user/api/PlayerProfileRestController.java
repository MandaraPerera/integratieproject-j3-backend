package be.kdg.ip.platform_service_backend.user.api;

import be.kdg.ip.platform_service_backend.user.api.dto.PlayerProfileDto;
import be.kdg.ip.platform_service_backend.user.application.PlayerProfileService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/me/profile")
public class PlayerProfileRestController {
    private final PlayerProfileService playerProfileService;

    public PlayerProfileRestController(PlayerProfileService playerProfileService) {
        this.playerProfileService = playerProfileService;
    }

    @PatchMapping
    public ResponseEntity<Void> updateProfile(
            @AuthenticationPrincipal JwtAuthenticationToken authentication,
            @RequestBody PlayerProfileDto dto
    ) {
        playerProfileService.updateProfileForAuthenticatedPlayer(authentication, dto);
        return ResponseEntity.noContent().build();
    }
}
