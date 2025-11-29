package be.kdg.ip.platform_service_backend.user.api;

import be.kdg.ip.platform_service_backend.user.api.dto.LibraryDto;
import be.kdg.ip.platform_service_backend.user.application.PlayerLibraryService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/library")
public class PlayerLibraryRestController {

    private final PlayerLibraryService playerLibraryService;

    public PlayerLibraryRestController(PlayerLibraryService playerLibraryService) {
        this.playerLibraryService = playerLibraryService;
    }

    @GetMapping
    public ResponseEntity<LibraryDto> getOwnLibrary(
            @AuthenticationPrincipal JwtAuthenticationToken authentication
    ) {
        LibraryDto library = playerLibraryService.getLibraryForAuthenticatedPlayer(authentication);
        return ResponseEntity.ok(library);
    }
}
