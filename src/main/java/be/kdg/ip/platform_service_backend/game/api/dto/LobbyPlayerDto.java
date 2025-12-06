package be.kdg.ip.platform_service_backend.game.api.dto;

import be.kdg.ip.platform_service_backend.game.domain.lobby.LobbyPlayer;

import java.time.LocalDateTime;
import java.util.UUID;

public record LobbyPlayerDto(
        UUID id,
        UUID playerId,
        boolean isHost,
        LocalDateTime joinedAt
) {
    public static LobbyPlayerDto from(final LobbyPlayer lobbyPlayer) {
        return new LobbyPlayerDto(
                lobbyPlayer.getId().id(),
                lobbyPlayer.getPlayerId().id(),
                lobbyPlayer.isHost(),
                lobbyPlayer.getJoinedAt()
        );
    }
}
