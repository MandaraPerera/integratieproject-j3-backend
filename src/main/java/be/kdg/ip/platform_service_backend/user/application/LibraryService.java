package be.kdg.ip.platform_service_backend.user.application;

import be.kdg.ip.platform_service_backend.game.domain.game.GameId;
import be.kdg.ip.platform_service_backend.shared.domain.LibraryId;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import be.kdg.ip.platform_service_backend.user.domain.library.Library;
import be.kdg.ip.platform_service_backend.user.domain.library.LibraryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class LibraryService {
    private final LibraryRepository repository;

    public LibraryService(LibraryRepository repository) {
        this.repository = repository;
    }

    public boolean toggleFavourite(LibraryId libraryId, GameId gameId) {
        Library library = repository.findById(libraryId)
                .orElseThrow(() -> new IllegalArgumentException("Library not found: " + libraryId));
        boolean isFavourite = library.toggleFavourite(gameId);
        repository.save(library);
        return isFavourite;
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