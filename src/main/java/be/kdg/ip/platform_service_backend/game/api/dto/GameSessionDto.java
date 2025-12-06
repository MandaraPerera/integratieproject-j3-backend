package be.kdg.ip.platform_service_backend.game.api.dto;

import be.kdg.ip.platform_service_backend.game.domain.session.GameSession;

import java.time.LocalDateTime;
import java.util.UUID;

public record GameSessionDto(
        UUID id,
        LocalDateTime startedAt,
        LocalDateTime endedAt
) {
    public static GameSessionDto from(final GameSession gameSession) {
        return new GameSessionDto(
                gameSession.getId().id(),
                gameSession.getStartedAt(),
                gameSession.getEndedAt()
        );
    }
}
