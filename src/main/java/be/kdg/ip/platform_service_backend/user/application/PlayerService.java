package be.kdg.ip.platform_service_backend.user.application;

import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import be.kdg.ip.platform_service_backend.user.domain.player.Player;
import be.kdg.ip.platform_service_backend.user.domain.player.PlayerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class PlayerService {

    private final PlayerRepository playerRepository;

    public PlayerService(PlayerRepository playerRepository) {
        this.playerRepository = playerRepository;
    }

    public Player findById(PlayerId playerId) {
        return playerRepository.findById(playerId).orElseThrow(playerId::notFound);
    }

    public void registerPlayerFromKeycloak(PlayerId playerId, String username, String email, String firstName, String lastName) {
        Player player = Player.create(playerId, username, email, firstName, lastName);
        playerRepository.save(player);
    }
}