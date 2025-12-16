package be.kdg.ip.platform_service_backend.game.infrastructure.messaging.event;

import be.kdg.ip.platform_service_backend.game.domain.game.Game;

public record GameRegisteredEvent(
        String name,
        String description,
        String category,
        int minPlayers,
        int maxPlayers,
        String imageUrl,
        String url
) {
    public static Game to(GameRegisteredEvent event) {
        return Game.create(
                event.name(),
                event.description(),
                event.category(),
                event.minPlayers(),
                event.maxPlayers(),
                event.imageUrl(),
                event.url()
        );
    }
}
