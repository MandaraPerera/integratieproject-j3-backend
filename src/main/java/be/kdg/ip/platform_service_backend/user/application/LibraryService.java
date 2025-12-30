package be.kdg.ip.platform_service_backend.user.application;

import be.kdg.ip.platform_service_backend.game.domain.game.GameId;
import be.kdg.ip.platform_service_backend.shared.domain.LibraryId;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import be.kdg.ip.platform_service_backend.user.domain.library.Library;
import be.kdg.ip.platform_service_backend.user.domain.library.LibraryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.Set;
import java.util.UUID;

@Service
@Transactional
public class LibraryService {
    private final LibraryRepository repository;

    public LibraryService(LibraryRepository repository) {
        this.repository = repository;
    }

    public Library getOrCreateLibraryForPlayer(PlayerId playerId) {;
        return repository.findByPlayerId(playerId)
                .orElseGet(() -> {
                    LibraryId newLibId = new LibraryId(UUID.randomUUID());
                    Library created = new Library(newLibId, playerId);
                    return repository.save(created);
                });
    }

    public boolean addFavouriteForCurrentPlayer(GameId gameId, PlayerId playerId) {
        Library library = getOrCreateLibraryForPlayer(playerId);
        boolean added = library.addFavourite(gameId);

        repository.save(library);
        return added;
    }

    public boolean deleteFavouriteForCurrentPlayer(GameId gameId, PlayerId playerId) {
        return repository.findByPlayerId(playerId)
                .map(library -> {
                    boolean removed = library.removeFavourite(gameId);
                    repository.save(library);
                    return removed;
                })
                .orElse(false);
    }

    @Transactional(readOnly = true)
    public boolean isFavouriteForCurrentPlayer(GameId gameId, PlayerId playerId) {
        Library library = getOrCreateLibraryForPlayer(playerId);

        return library.isFavourite(gameId);
    }

    @Transactional(readOnly = true)
    public Set<GameId> getFavouriteGamesForPlayer(PlayerId playerId) {
        return repository.findByPlayerId(playerId)
                .map(Library::getFavouriteGames)
                .orElse(Collections.emptySet());
    }

    public void addGameToPlayer(PlayerId playerId, GameId gameId) {
        Library library = repository.findByPlayerId(playerId)
                .orElseThrow(() -> new IllegalArgumentException("Library not found for player: " + playerId));
        library.addPurchasedGame(gameId);

        repository.save(library);
    }
}