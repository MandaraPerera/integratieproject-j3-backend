package be.kdg.ip.platform_service_backend.game.api.dto;


import be.kdg.ip.platform_service_backend.game.domain.Game;

import java.util.UUID;

public record GameDto(
        UUID uuid,
        String name,
        String description,
        String image,
        String url,
        Boolean active
) {

    public static GameDto from(final Game game) {
        return new GameDto(
                game.getGameId().uuid(),
                game.getName(),
                game.getDescription(),
                game.getImage(),
                game.getUrl(),
                game.isActive()
        );
    }
}
