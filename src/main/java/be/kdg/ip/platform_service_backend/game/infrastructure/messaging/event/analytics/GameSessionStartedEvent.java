package be.kdg.ip.platform_service_backend.game.infrastructure.messaging.event.analytics;

import be.kdg.ip.platform_service_backend.game.domain.lobby.Lobby;
import be.kdg.ip.platform_service_backend.game.domain.session.GameSession;
import be.kdg.ip.platform_service_backend.game.domain.session.GameSessionPlayer;
import be.kdg.ip.platform_service_backend.user.domain.player.Player;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record GameSessionStartedEvent(
        UUID sessionId,
        Instant timestamp,
        UUID playerId,
        String country,
        LocalDate birthdate,
        UUID gameId,
        String gameName,
        String gameCategory,
        Instant gameStartTime,
        List<SessionPlayer> players,
        int maxPlayers,
        UUID lobbyId,
        Instant joinedAt
) {
    public record SessionPlayer(UUID playerId, String username) {}

    public static GameSessionStartedEvent from(GameSession gameSession, Player player, Lobby lobby) {
        List<SessionPlayer> players = gameSession.getPlayers().stream()
                .map(p -> toSessionPlayer(p))
                .toList();

        return new GameSessionStartedEvent(
                gameSession.getId().id(),
                Instant.now(),
                player.getId().id(),
                player.getCountry() == null ? null : player.getCountry().name(),
                player.getBirthDate(),
                lobby.getGame().getId().id(),
                lobby.getGame().getName(),
                lobby.getGame().getCategory(),
                gameSession.getStartedAt(),
                players,
                lobby.getGame().getMaxPlayers(),
                lobby.getId().id(),
                lobby.getStartedAt()
        );
    }

    private static SessionPlayer toSessionPlayer(GameSessionPlayer p) {
        return new SessionPlayer(
                p.playerId().id(),
                p.username()
        );
    }
}
