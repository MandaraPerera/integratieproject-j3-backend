package be.kdg.ip.platform_service_backend.user.domain.player;

import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import be.kdg.ip.platform_service_backend.user.domain.library.Library;
import org.jmolecules.ddd.annotation.Repository;

import java.util.Optional;

@Repository
public interface PlayerRepository {
    Optional<Player> findById(PlayerId id);
    Player save(Player player);

    Optional<Library> getLibraryFromPlayer(PlayerId playerId);
}
