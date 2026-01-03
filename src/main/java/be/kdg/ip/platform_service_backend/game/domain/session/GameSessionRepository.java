package be.kdg.ip.platform_service_backend.game.domain.session;

import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import org.jmolecules.ddd.annotation.Repository;

import java.util.Optional;

@Repository
public interface GameSessionRepository {
    Optional<GameSession> findById(GameSessionId gameSessionId);

    long countSessionsPlayedByPlayer(PlayerId playerId);

    long countSessionsWonByPlayer(PlayerId playerId);

    long countSessionsDrawnByPlayer(PlayerId playerId);
}
