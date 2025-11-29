package be.kdg.ip.platform_service_backend.user.application;

import be.kdg.ip.platform_service_backend.user.domain.library.Library;
import be.kdg.ip.platform_service_backend.user.domain.player.Player;
import be.kdg.ip.platform_service_backend.user.domain.player.PlayerId;
import be.kdg.ip.platform_service_backend.user.domain.player.PlayerRepository;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class PlayerService {
    private final PlayerRepository dbPlayer;

    public PlayerService(@Qualifier("dbPlayerRepository") final PlayerRepository playerRepository) {
        this.dbPlayer = playerRepository;
    }

    @Transactional
    public Player findById(final PlayerId playerId) {
        return dbPlayer.findById(playerId).orElseThrow();
    }

    @Transactional
    public Library getLibraryFromPlayer(final PlayerId playerId) {
        return dbPlayer.getLibraryFromPlayer(playerId).orElseThrow();
    }
}