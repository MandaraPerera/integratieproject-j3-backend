package be.kdg.ip.platform_service_backend.games.domain.repository;

import be.kdg.ip.platform_service_backend.games.domain.Game;
import be.kdg.ip.platform_service_backend.games.domain.GameId;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.Optional;

@Repository
public interface GameRepository {
    Optional<Game> findById(GameId gameId);

    Collection<Game> findAllGames();
}
