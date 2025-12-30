package be.kdg.ip.platform_service_backend.user.application;

import be.kdg.ip.platform_service_backend.shared.domain.GameId;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import be.kdg.ip.platform_service_backend.user.UserContext;
import be.kdg.ip.platform_service_backend.user.domain.library.Library;
import be.kdg.ip.platform_service_backend.user.domain.library.LibraryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserContextImpl implements UserContext {

    private final LibraryRepository libraryRepository;

    public UserContextImpl(LibraryRepository libraryRepository) {
        this.libraryRepository = libraryRepository;
    }

    @Override
    @Transactional
    public void addGameToPlayer(PlayerId playerId, GameId gameId) {
        Library library = libraryRepository.findByPlayerId(playerId)
                .orElseThrow(() -> new IllegalArgumentException("Library not found for player: " + playerId));
        library.addPurchasedGame(gameId);

        libraryRepository.save(library);
    }
}
