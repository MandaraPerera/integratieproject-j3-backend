package be.kdg.ip.platform_service_backend.game.api.dto;

import be.kdg.ip.platform_service_backend.game.domain.session.GameSession;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record GameSessionDto(
        UUID id,
        Instant startedAt,
        Instant endedAt,
        List<UUID> players,
        List<String> playerUsernames
) {
    public static GameSessionDto from(final GameSession gameSession) {
        return new GameSessionDto(
                gameSession.getId().id(),
                gameSession.getStartedAt(),
                gameSession.getEndedAt(),
                gameSession.getPlayers().stream().map(PlayerId::id).toList(),
                gameSession.getPlayerUsernames()
        );
    }
}
