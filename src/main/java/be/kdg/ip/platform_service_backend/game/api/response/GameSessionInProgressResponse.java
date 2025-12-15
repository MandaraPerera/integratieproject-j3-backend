package be.kdg.ip.platform_service_backend.game.api.response;

import be.kdg.ip.platform_service_backend.game.domain.lobby.LobbyId;
import be.kdg.ip.platform_service_backend.game.domain.session.GameSession;

import java.util.List;
import java.util.UUID;

public record GameSessionInProgressResponse(
        String gameUrl,
        UUID lobbyId,
        boolean ended,
        UUID winner,
        List<UUID> players
) {
    public static GameSessionInProgressResponse from(GameSession gameSession, LobbyId lobbyId) {
        return new GameSessionInProgressResponse(
                gameSession.getGameUrl(),
                lobbyId.id(),
                gameSession.isEnded(),
                gameSession.getWinner() != null ? gameSession.getWinner().id() : null,
                gameSession.getPlayers().stream().map(player -> player.playerId().id()).toList()
        );
    }
}
