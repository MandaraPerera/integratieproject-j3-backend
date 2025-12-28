package be.kdg.ip.platform_service_backend.user.api;

import be.kdg.ip.platform_service_backend.user.application.LibraryService;
import be.kdg.ip.platform_service_backend.game.domain.game.GameId;
import be.kdg.ip.platform_service_backend.shared.domain.LibraryId;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/libraries")
public class LibraryController {
    private final LibraryService libraryService;

    public LibraryController(LibraryService libraryService) {
        this.libraryService = libraryService;
    }

    @PostMapping("/{libraryUuid}/favorites/{gameUuid}")
    public ResponseEntity<Boolean> toggleFavourite(
            @PathVariable UUID libraryUuid,
            @PathVariable UUID gameUuid
    ) {
        LibraryId libId = new LibraryId(libraryUuid);
        GameId gameId = new GameId(gameUuid);
        boolean nowFavourite = libraryService.toggleFavourite(libId, gameId);
        return ResponseEntity.ok(nowFavourite);
    }

    @PostMapping("/me/favorites/{gameUuid}")
    public ResponseEntity<Boolean> toggleFavouriteForCurrentPlayer(
            @PathVariable UUID gameUuid
    ) {
        GameId gameId = new GameId(gameUuid);
        boolean nowFavourite = libraryService.toggleFavouriteForCurrentPlayer(gameId);
        return ResponseEntity.ok(nowFavourite);
    }

    @GetMapping("/me/favorites/{gameUuid}")
    public ResponseEntity<Boolean> isFavouriteForCurrentPlayer(
            @PathVariable UUID gameUuid
    ) {
        GameId gameId = new GameId(gameUuid);
        boolean fav = libraryService.isFavouriteForCurrentPlayer(gameId);
        return ResponseEntity.ok(fav);
    }
}
