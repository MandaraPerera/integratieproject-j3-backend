package be.kdg.ip.platform_service_backend.game.domain.session;

import org.jmolecules.ddd.annotation.Repository;

import java.util.Optional;

@Repository
public interface GameSessionRepository {
    Optional<GameSession> findById(GameSessionId gameSessionId);
}
