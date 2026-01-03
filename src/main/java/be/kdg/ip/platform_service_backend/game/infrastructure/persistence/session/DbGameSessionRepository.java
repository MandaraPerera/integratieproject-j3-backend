package be.kdg.ip.platform_service_backend.game.infrastructure.persistence.session;

import be.kdg.ip.platform_service_backend.game.domain.session.GameSession;
import be.kdg.ip.platform_service_backend.game.domain.session.GameSessionId;
import be.kdg.ip.platform_service_backend.game.domain.session.GameSessionRepository;
import be.kdg.ip.platform_service_backend.game.infrastructure.persistence.session.jpa.JpaGameSessionEntity;
import be.kdg.ip.platform_service_backend.game.infrastructure.persistence.session.jpa.JpaGameSessionRepository;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class DbGameSessionRepository implements GameSessionRepository {

    private final JpaGameSessionRepository jpaGameSessionRepository;

    public DbGameSessionRepository(JpaGameSessionRepository jpaGameSessionRepository) {
        this.jpaGameSessionRepository = jpaGameSessionRepository;
    }

    @Override
    public Optional<GameSession> findById(GameSessionId gameSessionId) {
        return jpaGameSessionRepository.findById(gameSessionId.id())
                .map(JpaGameSessionEntity::toDomain);
    }

    @Override
    public long countSessionsPlayedByPlayer(PlayerId playerId) {
        return jpaGameSessionRepository.countSessionsPlayedByPlayerId(playerId.id());
    }

    @Override
    public long countSessionsWonByPlayer(PlayerId playerId) {
        return jpaGameSessionRepository.countSessionsWonByPlayerId(playerId.id());
    }

    @Override
    public long countSessionsDrawnByPlayer(PlayerId playerId) {
        return jpaGameSessionRepository.countDrawnSessionsByPlayerId(playerId.id());
    }
}
