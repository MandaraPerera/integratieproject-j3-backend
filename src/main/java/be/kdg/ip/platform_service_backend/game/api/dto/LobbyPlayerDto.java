package be.kdg.ip.platform_service_backend.game.api.dto;

import be.kdg.ip.platform_service_backend.game.domain.lobby.LobbyPlayer;

import java.time.Instant;
import java.util.UUID;

public record LobbyPlayerDto(
        UUID id,
        UUID playerId,
        String username,
        boolean isHost,
        Instant joinedAt
) {
    public static LobbyPlayerDto from(final LobbyPlayer lobbyPlayer) {
        return new LobbyPlayerDto(
                lobbyPlayer.getId().id(),
                lobbyPlayer.getPlayerId().id(),
                lobbyPlayer.getUsername(),
                lobbyPlayer.isHost(),
                lobbyPlayer.getJoinedAt()
        );
    }
}
