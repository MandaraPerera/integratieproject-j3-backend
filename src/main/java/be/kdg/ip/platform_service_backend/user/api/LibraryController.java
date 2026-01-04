package be.kdg.ip.platform_service_backend.user.api;

import be.kdg.ip.platform_service_backend.shared.domain.GameId;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import be.kdg.ip.platform_service_backend.user.application.LibraryService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/libraries")
public class LibraryController {
    private final LibraryService libraryService;

    public LibraryController(LibraryService libraryService) {
        this.libraryService = libraryService;
    }

    @GetMapping("/me/favorites/{gameUuid}")
    public ResponseEntity<Boolean> isFavouriteForCurrentPlayer(
            @PathVariable UUID gameUuid, Authentication authentication) {
        Jwt jwt = (Jwt) authentication.getPrincipal();
        UUID playerId = UUID.fromString(jwt.getSubject());

        boolean isFavourite = libraryService.isFavouriteForCurrentPlayer(new GameId(gameUuid), new PlayerId(playerId));

        return ResponseEntity.ok(isFavourite);
    }

    @PostMapping("/me/favorites/{gameUuid}")
    public ResponseEntity<Boolean> toggleFavouriteForCurrentPlayer(
            @PathVariable UUID gameUuid, Authentication authentication
    ) {
        Jwt jwt = (Jwt) authentication.getPrincipal();
        UUID playerId = UUID.fromString(jwt.getSubject());

        boolean isFavourite = libraryService.addFavouriteForCurrentPlayer(new GameId(gameUuid), new PlayerId(playerId));

        return ResponseEntity.ok(isFavourite);
    }

    @DeleteMapping("/me/favorites/{gameUuid}")
    public ResponseEntity<Boolean> removeFavouriteForCurrentPlayer(
            @PathVariable UUID gameUuid, Authentication authentication
    ) {
        Jwt jwt = (Jwt) authentication.getPrincipal();
        UUID playerId = UUID.fromString(jwt.getSubject());

        boolean removed = libraryService.deleteFavouriteForCurrentPlayer(new GameId(gameUuid), new PlayerId(playerId));

        return ResponseEntity.ok(removed);
    }

    @GetMapping("/me/purchased/{gameUuid}")
    public ResponseEntity<Boolean> isPurchasedForCurrentPlayer(
            @PathVariable UUID gameUuid, Authentication authentication
    ) {
        Jwt jwt = (Jwt) authentication.getPrincipal();
        UUID playerId = UUID.fromString(jwt.getSubject());

        boolean isPurchased = libraryService.isPurchasedForCurrentPlayer(new GameId(gameUuid), new PlayerId(playerId));

        return ResponseEntity.ok(isPurchased);
    }

    @GetMapping("/me/favorites")
    public ResponseEntity<List<UUID>> getFavoritesForCurrentPlayer(Authentication authentication) {
        Jwt jwt = (Jwt) authentication.getPrincipal();
        UUID playerId = UUID.fromString(jwt.getSubject());

        Set<GameId> favourites = libraryService.getFavouriteGamesForPlayer(new PlayerId(playerId));
        List<UUID> ids = favourites.stream().map(GameId::id).collect(Collectors.toList());

        return ResponseEntity.ok(ids);
    }

    @GetMapping("/me/purchased")
    public ResponseEntity<List<UUID>> getPurchasedForCurrentPlayer(Authentication authentication) {
        Jwt jwt = (Jwt) authentication.getPrincipal();
        UUID playerId = UUID.fromString(jwt.getSubject());

        Set<GameId> favourites = libraryService.getPurchasedGamesForPlayer(new PlayerId(playerId));
        List<UUID> ids = favourites.stream().map(GameId::id).collect(Collectors.toList());

        return ResponseEntity.ok(ids);
    }
}
