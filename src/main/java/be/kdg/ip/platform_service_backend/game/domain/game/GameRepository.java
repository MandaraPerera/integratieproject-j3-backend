package be.kdg.ip.platform_service_backend.game.domain.game;

import be.kdg.ip.platform_service_backend.shared.domain.GameId;
import org.jmolecules.ddd.annotation.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GameRepository {
    Optional<Game> findById(GameId gameId);

    List<Game> findAllGames();

    List<Game> findActiveGames();

    void save(Game game);
}
