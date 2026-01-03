package be.kdg.ip.platform_service_backend.user.domain.player;

import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import org.jmolecules.ddd.annotation.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PlayerRepository {
    void save(Player player);

    Optional<Player> findById(PlayerId playerId);

    Optional<Player> findByUsername(String username);

    List<Player> findAll();
}
