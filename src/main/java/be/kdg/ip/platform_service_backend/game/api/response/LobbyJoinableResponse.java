package be.kdg.ip.platform_service_backend.game.api.response;

import be.kdg.ip.platform_service_backend.game.domain.lobby.Lobby;

import java.time.Instant;
import java.util.UUID;

public record LobbyJoinableResponse(
        UUID id,
        Instant startedAt,
        String status,
        String hostUsername,
        int playersInLobby,
        int maxPlayers
) {
    public static LobbyJoinableResponse from(final Lobby lobby) {
        return new LobbyJoinableResponse(
                lobby.getId().id(),
                lobby.getStartedAt(),
                lobby.getStatus().name(),
                lobby.getHost().getUsername(),
                lobby.getLobbyPlayers().size(),
                lobby.getGame().getMaxPlayers()
        );
    }
}
