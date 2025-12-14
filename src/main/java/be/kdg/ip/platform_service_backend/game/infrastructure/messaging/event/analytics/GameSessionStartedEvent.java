package be.kdg.ip.platform_service_backend.game.infrastructure.messaging.event.analytics;

import be.kdg.ip.platform_service_backend.game.domain.game.Game;
import be.kdg.ip.platform_service_backend.game.domain.lobby.Lobby;
import be.kdg.ip.platform_service_backend.game.domain.session.GameSession;
import be.kdg.ip.platform_service_backend.game.domain.session.GameSessionPlayer;
import be.kdg.ip.platform_service_backend.user.domain.player.Player;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record GameSessionStartedEvent(
        UUID sessionId,
        Instant timestamp,
        //player
        UUID playerId,
        String country,
        Instant birthdate,
        //game
        UUID gameId,
        String gameName,
        String gameCategory,
        //session
        Instant gameStartTime,
        List<GameSessionPlayer> players,
        //lobby
        UUID lobbyId,
        Instant joinedAt
) {
    public static GameSessionStartedEvent from(GameSession gameSession, Player player, Game game, Lobby lobby) {
       return new GameSessionStartedEvent(
               gameSession.getId().id(),
               Instant.now(),
               player.getId().id(),
               player.getCountry(),
               player.getBirthDate(),
               game.getId().id(),
               game.getName(),
               game.getCategory(),
               gameSession.getStartedAt(),
               gameSession.getPlayers(),
               lobby.getId().id(),
               lobby.getStartedAt()
       );
   }
}

