package be.kdg.ip.platform_service_backend.user.application;

import be.kdg.ip.platform_service_backend.shared.domain.GameId;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import be.kdg.ip.platform_service_backend.user.domain.library.Library;
import be.kdg.ip.platform_service_backend.user.domain.library.LibraryRepository;
import be.kdg.ip.platform_service_backend.user.domain.library.exception.GameAlreadyInFavouritesException;
import be.kdg.ip.platform_service_backend.user.domain.library.exception.GameNotInFavouritesException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.Set;

@Service
@Transactional
public class LibraryService {
    private final LibraryRepository repository;

    public LibraryService(LibraryRepository repository) {
        this.repository = repository;
    }

    public Library createForPlayer(PlayerId playerId) {
        Library library = Library.create(playerId);
        return repository.save(library);
    }

    public Library getForPlayer(PlayerId playerId) {
        return repository.findByPlayerId(playerId)
                .orElseThrow(() -> new IllegalStateException("Library not found for player: " + playerId.id()));
    }

    public boolean addFavouriteForCurrentPlayer(GameId gameId, PlayerId playerId) {
        Library library = getForPlayer(playerId);
        if (library.isFavourite(gameId)) throw new GameAlreadyInFavouritesException();
        boolean added = library.addFavourite(gameId);

        repository.save(library);
        return added;
    }

    public boolean deleteFavouriteForCurrentPlayer(GameId gameId, PlayerId playerId) {
        Library library = getForPlayer(playerId);
        if (!library.isFavourite(gameId)) throw new GameNotInFavouritesException();
        boolean removed = library.removeFavourite(gameId);

        repository.save(library);
        return removed;
    }

    @Transactional(readOnly = true)
    public boolean isFavouriteForCurrentPlayer(GameId gameId, PlayerId playerId) {
        Library library = getForPlayer(playerId);

        return library.isFavourite(gameId);
    }

    @Transactional(readOnly = true)
    public boolean isPurchasedForCurrentPlayer(GameId gameId, PlayerId playerId) {
        Library library = getForPlayer(playerId);

        return library.isPurchased(gameId);
    }

    @Transactional(readOnly = true)
    public Set<GameId> getFavouriteGamesForPlayer(PlayerId playerId) {
        return repository.findByPlayerId(playerId)
                .map(Library::getFavouriteGames)
                .orElse(Collections.emptySet());
    }

    @Transactional(readOnly = true)
    public Set<GameId> getPurchasedGamesForPlayer(PlayerId playerId) {
        return repository.findByPlayerId(playerId)
                .map(Library::getPurchasedGames)
                .orElse(Collections.emptySet());
    }
}
