package be.kdg.ip.platform_service_backend.game.infrastructure.persistence.game;

import be.kdg.ip.platform_service_backend.game.domain.game.Game;
import be.kdg.ip.platform_service_backend.game.domain.game.GameRepository;
import be.kdg.ip.platform_service_backend.game.infrastructure.persistence.game.jpa.JpaGameEntity;
import be.kdg.ip.platform_service_backend.game.infrastructure.persistence.game.jpa.JpaGameRepository;
import be.kdg.ip.platform_service_backend.shared.domain.GameId;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class DbGameRepository implements GameRepository {
    private final JpaGameRepository jpaGameRepository;

    public DbGameRepository(JpaGameRepository jpaGameRepository) {
        this.jpaGameRepository = jpaGameRepository;
    }

    @Override
    public Optional<Game> findById(GameId gameId) {
        return this.jpaGameRepository.findById(gameId.id())
                        .map(JpaGameEntity::toDomain);
    }

    @Override
    public List<Game> findAllGames() {
        return this.jpaGameRepository.findAll()
                .stream().map(JpaGameEntity::toDomain).toList();
    }

    @Override
    public List<Game> findActiveGames() {
        return this.jpaGameRepository.findAllByIsActiveTrue()
                .stream().map(JpaGameEntity::toDomain).toList();
    }

    @Override
    public void save(Game game) {
        JpaGameEntity jpaGameEntity = JpaGameEntity.fromDomain(game);
        this.jpaGameRepository.save(jpaGameEntity);
    }
}
