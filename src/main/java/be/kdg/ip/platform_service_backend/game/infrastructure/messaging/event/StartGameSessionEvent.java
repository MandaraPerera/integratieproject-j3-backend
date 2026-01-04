package be.kdg.ip.platform_service_backend.game.infrastructure.messaging.event;

import be.kdg.ip.platform_service_backend.game.domain.session.GameSession;
import be.kdg.ip.platform_service_backend.game.domain.session.GameSessionPlayer;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record StartGameSessionEvent(
        UUID sessionId,
        List<StartGameSessionEventPlayer> players,
        Instant startedAt
) {
    public static StartGameSessionEvent from(GameSession gameSession) {
        return new StartGameSessionEvent(
                gameSession.getId().id(),
                gameSession.getPlayers().stream().map(StartGameSessionEventPlayer::from).toList(),
                gameSession.getStartedAt()
        );
    }

    public record StartGameSessionEventPlayer(
            UUID playerId,
            String username
    ) {
        public static StartGameSessionEventPlayer from(GameSessionPlayer gameSessionPlayer) {
            return new StartGameSessionEventPlayer(gameSessionPlayer.playerId().id(), gameSessionPlayer.username());
        }
    }
}
