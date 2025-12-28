package be.kdg.ip.platform_service_backend.user.application;

import be.kdg.ip.platform_service_backend.game.domain.game.GameId;
import be.kdg.ip.platform_service_backend.shared.domain.LibraryId;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import be.kdg.ip.platform_service_backend.user.domain.library.Library;
import be.kdg.ip.platform_service_backend.user.domain.library.LibraryRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class LibraryService {
    private final LibraryRepository repository;

    public LibraryService(LibraryRepository repository) {
        this.repository = repository;
    }

    private Library createLibraryForCurrentPlayer(LibraryId libraryId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName() == null) {
            throw new IllegalStateException("No authenticated player available to create library");
        }

        UUID playerUuid;
        try {
            playerUuid = UUID.fromString(auth.getName());
        } catch (IllegalArgumentException ex) {
            throw new IllegalStateException("Authenticated principal name is not a UUID: " + auth.getName(), ex);
        }

        PlayerId playerId = new PlayerId(playerUuid);
        Library newLibrary = new Library(libraryId, playerId);
        return repository.save(newLibrary);
    }

    @Transactional
    public boolean toggleFavourite(LibraryId libraryId, GameId gameId) {
        Library library = repository.findById(libraryId)
                .orElseThrow(() -> new IllegalArgumentException("Library not found: " + libraryId));
        boolean nowFavourite = library.toggleFavourite(gameId);
        repository.save(library);
        return nowFavourite;
    }

    @Transactional
    public boolean toggleFavouriteForCurrentPlayer(GameId gameId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName() == null) {
            throw new IllegalStateException("No authenticated player available");
        }

        UUID playerUuid = UUID.fromString(auth.getName());
        PlayerId playerId = new PlayerId(playerUuid);

        Optional<Library> optLibrary = repository.findByPlayerId(playerId);
        Library library = optLibrary.orElseGet(() -> {
            LibraryId newLibId = new LibraryId(UUID.randomUUID());
            Library created = new Library(newLibId, playerId);
            return repository.save(created);
        });

        boolean nowFavourite = library.toggleFavourite(gameId);
        repository.save(library);
        return nowFavourite;
    }

    public boolean isFavouriteForCurrentPlayer(GameId gameId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName() == null) {
            return false;
        }

        UUID playerUuid;
        try {
            playerUuid = UUID.fromString(auth.getName());
        } catch (IllegalArgumentException ex) {
            return false;
        }

        PlayerId playerId = new PlayerId(playerUuid);
        return repository.findByPlayerId(playerId)
                .map(library -> library.isFavourite(gameId))
                .orElse(false);
    }

    public void addGameToPlayer(PlayerId playerId, GameId gameId) {
        Library library = repository.findByPlayerId(playerId)
                .orElseThrow(() -> new IllegalArgumentException("Library not found for player: " + playerId));

        library.addPurchasedGame(gameId);
        repository.save(library);
    }

    public boolean addFavourite(LibraryId libraryId, GameId gameId) {
        Library library = repository.findById(libraryId)
                .orElseThrow(() -> new IllegalArgumentException("Library not found: " + libraryId));
        boolean added = library.addFavourite(gameId);
        repository.save(library);
        return added;
    }

    public boolean removeFavourite(LibraryId libraryId, GameId gameId) {
        Library library = repository.findById(libraryId)
                .orElseThrow(() -> new IllegalArgumentException("Library not found: " + libraryId));
        boolean removed = library.removeFavourite(gameId);
        repository.save(library);
        return removed;
    }
}