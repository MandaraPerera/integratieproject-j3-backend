package be.kdg.ip.platform_service_backend.game.infrastructure.dbRepo;

import be.kdg.ip.platform_service_backend.game.domain.Game;
import be.kdg.ip.platform_service_backend.game.domain.GameId;
import be.kdg.ip.platform_service_backend.game.domain.repository.GameRepository;
import be.kdg.ip.platform_service_backend.game.infrastructure.jpa.JpaGameEntity;
import be.kdg.ip.platform_service_backend.game.infrastructure.jpa.JpaGameRepository;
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
        return this.jpaGameRepository.findById(gameId.uuid()).
                map(JpaGameEntity::toDomain);
    }

    @Override
    public List<Game> findAllGames() {
        return this.jpaGameRepository.findAll()
                .stream().map(JpaGameEntity::toDomain).toList();
    }

    @Override
    public List<Game> findActiveGames() {
        return this.jpaGameRepository.findAllByActiveTrue()
                .stream().map(JpaGameEntity::toDomain).toList();
    }
}
