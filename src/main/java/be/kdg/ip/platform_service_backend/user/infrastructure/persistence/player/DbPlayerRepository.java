package be.kdg.ip.platform_service_backend.user.infrastructure.persistence.player;

import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import be.kdg.ip.platform_service_backend.user.domain.player.Player;
import be.kdg.ip.platform_service_backend.user.domain.player.PlayerRepository;
import be.kdg.ip.platform_service_backend.user.infrastructure.persistence.player.jpa.JpaPlayerEntity;
import be.kdg.ip.platform_service_backend.user.infrastructure.persistence.player.jpa.JpaPlayerRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
@Repository
public class DbPlayerRepository implements PlayerRepository {

    private final JpaPlayerRepository jpaPlayerRepository;

    public DbPlayerRepository(JpaPlayerRepository jpaPlayerRepository) {
        this.jpaPlayerRepository = jpaPlayerRepository;
    }

    @Override
    public void save(Player player) {
        JpaPlayerEntity jpaPlayerEntity = JpaPlayerEntity.fromDomain(player);
        jpaPlayerRepository.save(jpaPlayerEntity);
    }

    @Override
    public Optional<Player> findById(PlayerId playerId) {
        return this.jpaPlayerRepository.findById(playerId.id()).
                map(JpaPlayerEntity::toDomain);
    }

    @Override
    public Optional<Player> findByUsername(String username) {
        return this.jpaPlayerRepository.findByUsername(username)
                .map(JpaPlayerEntity::toDomain);
    }

    @Override
    public List<Player> findAll() {
        return jpaPlayerRepository.findAll()
                .stream()
                .map(JpaPlayerEntity::toDomain)
                .toList();
    }


}
