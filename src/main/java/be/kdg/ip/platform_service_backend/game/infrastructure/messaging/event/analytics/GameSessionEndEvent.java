package be.kdg.ip.platform_service_backend.game.infrastructure.messaging.event.analytics;

import be.kdg.ip.platform_service_backend.game.domain.game.Game;
import be.kdg.ip.platform_service_backend.game.domain.session.GameSession;
import be.kdg.ip.platform_service_backend.game.domain.session.GameSessionPlayer;
import be.kdg.ip.platform_service_backend.user.domain.player.Player;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record GameSessionEndEvent(
        UUID sessionId,
        Instant timestamp,
        UUID playerId,
        String country,
        LocalDate birthdate,
        UUID gameId,
        String gameName,
        String gameCategory,
        Instant sessionStart,
        Instant sessionEnd,
        Long sessionDuration,
        UUID winner,
        List<SessionPlayer> players,
        int maxPlayers
) {
    public record SessionPlayer(UUID playerId, String username) {}

    public static GameSessionEndEvent from(GameSession gameSession, Player player, Game game) {
        long duration = gameSession.getEndedAt().getEpochSecond() - gameSession.getStartedAt().getEpochSecond();
        UUID winnerId = gameSession.getWinner() == null ? null : gameSession.getWinner().id();

        List<SessionPlayer> players = gameSession.getPlayers().stream()
                .map(GameSessionEndEvent::toSessionPlayer)
                .toList();

        return new GameSessionEndEvent(
                gameSession.getId().id(),
                Instant.now(),
                player.getId().id(),
                player.getCountry().name(),
                player.getBirthDate(),
                game.getId().id(),
                game.getName(),
                game.getCategory(),
                gameSession.getStartedAt(),
                gameSession.getEndedAt(),
                duration,
                winnerId,
                players,
                game.getMaxPlayers()
        );
    }

    private static SessionPlayer toSessionPlayer(GameSessionPlayer p) {
        return new SessionPlayer(
                p.playerId().id(),
                p.username()
        );
    }
}
