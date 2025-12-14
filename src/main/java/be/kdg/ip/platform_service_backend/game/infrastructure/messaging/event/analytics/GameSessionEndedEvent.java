package be.kdg.ip.platform_service_backend.game.infrastructure.messaging.event.analytics;

import be.kdg.ip.platform_service_backend.game.domain.game.Game;
import be.kdg.ip.platform_service_backend.game.domain.session.GameSession;
import be.kdg.ip.platform_service_backend.game.domain.session.GameSessionPlayer;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import be.kdg.ip.platform_service_backend.user.domain.player.Player;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record GameSessionEndedEvent(
        UUID sessionId,
        Instant timestamp,
        //player
        UUID playerId,
        String country,
        Instant birthdate,
        // game
        UUID gameId,
        String gameName,
        String gameCategory,
        // session
        Instant sessionStart,
        Instant sessionEnd,
        Long sessionDuration,
        PlayerId winner,
        List<GameSessionPlayer> players
) {
   public static GameSessionEndedEvent from(GameSession gameSession,
                                            Player player,
                                            Game game
   ) {
       long duration = gameSession.getEndedAt().getEpochSecond() - gameSession.getStartedAt().getEpochSecond();
       return new GameSessionEndedEvent(
               gameSession.getId().id(),
               Instant.now(),
               player.getId().id(),
               player.getCountry(),
               player.getBirthDate(),
               game.getId().id(),
               game.getName(),
               game.getCategory(),
               gameSession.getStartedAt(),
               gameSession.getEndedAt(),
               duration,
               gameSession.getWinner(),
               gameSession.getPlayers()
       );
   }
}

