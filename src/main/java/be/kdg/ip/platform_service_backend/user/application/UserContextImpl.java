package be.kdg.ip.platform_service_backend.user.application;

import be.kdg.ip.platform_service_backend.shared.domain.GameId;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import be.kdg.ip.platform_service_backend.shared.dto.PurchasePlayerDto;
import be.kdg.ip.platform_service_backend.user.UserContext;
import be.kdg.ip.platform_service_backend.user.domain.library.Library;
import be.kdg.ip.platform_service_backend.user.domain.library.LibraryRepository;
import be.kdg.ip.platform_service_backend.user.domain.player.Player;
import be.kdg.ip.platform_service_backend.user.domain.player.PlayerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserContextImpl implements UserContext {

    private final LibraryRepository libraryRepository;
    private final PlayerRepository playerRepository;
    private final LibraryService libraryService;

    public UserContextImpl(
            LibraryRepository libraryRepository,
            PlayerRepository playerRepository,
            LibraryService libraryService
    ) {
        this.libraryRepository = libraryRepository;
        this.playerRepository = playerRepository;
        this.libraryService = libraryService;
    }

    @Override
    @Transactional
    public void addGameToPlayer(PlayerId playerId, GameId gameId) {
        Library library = libraryRepository.findByPlayerId(playerId)
                .orElseThrow(() -> new IllegalArgumentException("Library not found for player: " + playerId));
        library.addPurchasedGame(gameId);

        libraryRepository.save(library);
    }

    @Override
    public PurchasePlayerDto getCountryAndBirthdate(PlayerId playerId) {
        Player player = playerRepository.findById(playerId).orElseThrow(playerId::notFound);
        return new PurchasePlayerDto(
                player.getCountry() == null ? null : player.getCountry().name(), player.getBirthDate()
        );
    }

    @Override
    public boolean isNotPurchasedByPlayer(GameId gameId, PlayerId playerId) {
        return !libraryService.isPurchasedForCurrentPlayer(gameId, playerId);
    }
}
