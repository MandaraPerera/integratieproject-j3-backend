package be.kdg.ip.platform_service_backend.game.domain.repository;

import be.kdg.ip.platform_service_backend.game.domain.Game;
import be.kdg.ip.platform_service_backend.game.domain.GameId;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.Optional;

@Repository
public interface GameRepository {
    Optional<Game> findById(GameId gameId);

    Collection<Game> findAllGames();
}
