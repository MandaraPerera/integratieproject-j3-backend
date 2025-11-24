package be.kdg.ip.platform_service_backend.games.infrastructure.dbRepo;

import be.kdg.ip.platform_service_backend.games.domain.Game;
import be.kdg.ip.platform_service_backend.games.domain.GameId;
import be.kdg.ip.platform_service_backend.games.domain.repository.GameRepository;
import be.kdg.ip.platform_service_backend.games.infrastructure.jpa.JpaGameEntity;
import be.kdg.ip.platform_service_backend.games.infrastructure.jpa.JpaGameRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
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
                map(JpaGameEntity::toDomain);    }

    @Override
    public Collection<Game> findAllGames() {
        return this.jpaGameRepository.findAllGames()
                .stream().map(JpaGameEntity::toDomain).toList();
    }
}
