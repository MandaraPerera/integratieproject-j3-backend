package be.kdg.ip.platform_service_backend.game.api.dto;


import be.kdg.ip.platform_service_backend.game.domain.game.Game;

import java.util.UUID;

public record GameDto(
        UUID id,
        String name,
        String description,
        int maxPlayers,
        String imageUrl,
        String url,
        Boolean isActive
) {
    public static GameDto from(final Game game) {
        return new GameDto(
                game.getId().id(),
                game.getName(),
                game.getDescription(),
                game.getMaxPlayers(),
                game.getImageUrl(),
                game.getUrl(),
                game.isActive()
        );
    }
}
