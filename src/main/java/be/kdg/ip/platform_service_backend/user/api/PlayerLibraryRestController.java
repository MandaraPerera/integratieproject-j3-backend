package be.kdg.ip.platform_service_backend.user.api;

import be.kdg.ip.platform_service_backend.user.api.dto.LibraryDto;
import be.kdg.ip.platform_service_backend.user.application.PlayerLibraryService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/library")
public class PlayerLibraryRestController {

    private final PlayerLibraryService playerLibraryService;

    public PlayerLibraryRestController(PlayerLibraryService playerLibraryService) {
        this.playerLibraryService = playerLibraryService;
    }

    @GetMapping
    @RequestMapping("/myLibrary")
    public ResponseEntity<LibraryDto> getOwnLibrary(
            @AuthenticationPrincipal JwtAuthenticationToken authentication
    ) {
        LibraryDto library = playerLibraryService.getLibraryForAuthenticatedPlayer(authentication);
        return ResponseEntity.ok(library);
    }

    @PostMapping("/{gameId}")
    public ResponseEntity<Void> addGameToLibrary(
            @AuthenticationPrincipal JwtAuthenticationToken authentication,
            @PathVariable UUID gameId
    ) {
        playerLibraryService.addGameToLibraryForAuthenticatedPlayer(authentication, gameId);
        return ResponseEntity.noContent().build();
    }
}
