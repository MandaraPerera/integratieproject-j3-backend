package be.kdg.ip.platform_service_backend.user.infrastructure.dbRepo;

import be.kdg.ip.platform_service_backend.user.domain.library.Library;
import be.kdg.ip.platform_service_backend.user.domain.player.Player;
import be.kdg.ip.platform_service_backend.user.domain.player.PlayerId;
import be.kdg.ip.platform_service_backend.user.domain.player.PlayerRepository;
import be.kdg.ip.platform_service_backend.user.infrastructure.jpa.JpaPlayerEntity;
import be.kdg.ip.platform_service_backend.user.infrastructure.jpa.JpaPlayerRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
@Repository
public class DbPlayerRepository implements PlayerRepository {

    private final JpaPlayerRepository jpaPlayerRepository;

    public DbPlayerRepository(JpaPlayerRepository jpaPlayerRepository) {
        this.jpaPlayerRepository = jpaPlayerRepository;
    }
    @Override
    public Optional<Player> findById(PlayerId id) {
        return this.jpaPlayerRepository.findById(id.uuid()).
                map(JpaPlayerEntity::toDomain);
    }

    @Override
    public Player save(Player player) {
        JpaPlayerEntity jpaPlayerEntity = JpaPlayerEntity.fromDomain(player);
        this.jpaPlayerRepository.save(jpaPlayerEntity);

        return player;
    }

    @Override
    public Optional<Library> getLibraryFromPlayer(PlayerId playerId) {
        return jpaPlayerRepository.findById(playerId.uuid())
                .map(JpaPlayerEntity::toDomain)
                .map(Player::getLibrary);
    }
}
