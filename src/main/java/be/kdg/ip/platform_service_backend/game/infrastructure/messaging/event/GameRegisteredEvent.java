package be.kdg.ip.platform_service_backend.game.infrastructure.messaging.event;

import be.kdg.ip.platform_service_backend.game.domain.game.Game;
import be.kdg.ip.platform_service_backend.shared.domain.Money;

import java.math.BigDecimal;
import java.util.Currency;

public record GameRegisteredEvent(
        String name,
        String description,
        String category,
        int minPlayers,
        int maxPlayers,
        String imageUrl,
        String url,
        long priceMinor,
        int priceScale,
        String currencyCode
) {
    public static Game to(GameRegisteredEvent event) {
        return Game.create(
                event.name(),
                event.description(),
                event.category(),
                event.minPlayers(),
                event.maxPlayers(),
                event.imageUrl(),
                event.url(),
                new Money(
                        BigDecimal.valueOf(event.priceMinor(), event.priceScale()),
                        Currency.getInstance(event.currencyCode())
                )
        );
    }
}
