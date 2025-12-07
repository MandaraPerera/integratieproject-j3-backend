package be.kdg.ip.platform_service_backend.game.api.dto;

import be.kdg.ip.platform_service_backend.game.domain.lobby.Lobby;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record LobbyDto(
        UUID id,
        Instant startedAt,
        Instant endedAt,
        String status,
        boolean isMatchmakingOpen,
        GameDto game,
        List<LobbyPlayerDto> players,
        List<GameSessionDto> sessions
) {
    public static LobbyDto from(final Lobby lobby) {
        return new LobbyDto(
                lobby.getId().id(),
                lobby.getStartedAt(),
                lobby.getEndedAt(),
                lobby.getStatus().name(),
                lobby.isMatchmakingOpen(),
                GameDto.from(lobby.getGame()),
                lobby.getLobbyPlayers().stream().map(LobbyPlayerDto::from).toList(),
                lobby.getGameSessions().stream().map(GameSessionDto::from).toList()
        );
    }
}
