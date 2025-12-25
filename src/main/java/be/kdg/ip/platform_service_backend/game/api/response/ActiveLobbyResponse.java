package be.kdg.ip.platform_service_backend.game.api.response;

import be.kdg.ip.platform_service_backend.game.domain.lobby.Lobby;

import java.util.UUID;

public record ActiveLobbyResponse(
        UUID id,
        String hostUsername,
        int playersInLobby,
        int maxPlayers
) {
    public static ActiveLobbyResponse from(final Lobby lobby) {
        return new ActiveLobbyResponse(
                lobby.getId().id(),
                lobby.getHost().getUsername(),
                lobby.getLobbyPlayers().size(),
                lobby.getGame().getMaxPlayers()
        );
    }
}
