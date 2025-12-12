package be.kdg.ip.platform_service_backend.game.api.dto;

import be.kdg.ip.platform_service_backend.game.domain.session.GameSessionPlayer;

import java.util.UUID;

public record GameSessionPlayerDto(
        UUID playerId,
        String username
) {
    public static GameSessionPlayerDto from(GameSessionPlayer gameSessionPlayer) {
        return new GameSessionPlayerDto(gameSessionPlayer.playerId().id(), gameSessionPlayer.username());
    }
}
