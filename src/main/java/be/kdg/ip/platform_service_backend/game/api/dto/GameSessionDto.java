package be.kdg.ip.platform_service_backend.game.api.dto;

import be.kdg.ip.platform_service_backend.game.domain.session.GameSession;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record GameSessionDto(
        UUID id,
        Instant startedAt,
        Instant endedAt,
        String gameUrl,
        String winner,
        List<GameSessionPlayerDto> players
) {
    public static GameSessionDto from(final GameSession gameSession) {
        return new GameSessionDto(
                gameSession.getId().id(),
                gameSession.getStartedAt(),
                gameSession.getEndedAt(),
                gameSession.getGameUrl(),
                gameSession.getWinner(),
                gameSession.getPlayers().stream().map(GameSessionPlayerDto::from).toList()
        );
    }
}
