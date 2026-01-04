package be.kdg.ip.platform_service_backend.game.domain.session;

import be.kdg.ip.platform_service_backend.game.domain.lobby.LobbyPlayer;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;

public record GameSessionPlayer(
        PlayerId playerId,
        String username
) {
    public static GameSessionPlayer fromLobbyPlayer(LobbyPlayer lobbyPlayer) {
        return new GameSessionPlayer(lobbyPlayer.getPlayerId(), lobbyPlayer.getUsername());
    }
}
