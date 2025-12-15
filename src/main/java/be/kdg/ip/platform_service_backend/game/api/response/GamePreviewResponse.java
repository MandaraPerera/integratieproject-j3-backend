package be.kdg.ip.platform_service_backend.game.api.response;

import be.kdg.ip.platform_service_backend.game.domain.game.Game;

import java.util.UUID;

public record GamePreviewResponse(
    UUID id,
    String imageUrl
) {
    public static GamePreviewResponse from(final Game game) {
        return new GamePreviewResponse(
                game.getId().id(),
                game.getImageUrl()
        );
    }
}
