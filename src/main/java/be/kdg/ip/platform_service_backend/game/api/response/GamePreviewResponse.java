package be.kdg.ip.platform_service_backend.game.api.response;

import be.kdg.ip.platform_service_backend.game.domain.game.Game;

import java.util.UUID;

public record GamePreviewResponse(
    UUID id,
    String name,
    String description,
    int minPlayers,
    int maxPlayers,
    String imageUrl
) {
    public static GamePreviewResponse from(final Game game) {
        return new GamePreviewResponse(
                game.getId().id(),
                game.getName(),
                game.getDescription(),
                game.getMinPlayers(),
                game.getMaxPlayers(),
                game.getImageUrl()
        );
    }
}
