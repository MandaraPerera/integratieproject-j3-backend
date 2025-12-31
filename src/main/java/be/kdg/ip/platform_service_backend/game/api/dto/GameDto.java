package be.kdg.ip.platform_service_backend.game.api.dto;


import be.kdg.ip.platform_service_backend.game.domain.game.Game;

import java.math.BigDecimal;
import java.util.UUID;

public record GameDto(
        UUID id,
        String name,
        String description,
        String category,
        int minPlayers,
        int maxPlayers,
        String imageUrl,
        String url,
        Boolean isActive,
        long totalPriceMinor,
        int totalPriceScale,
        String currencyCode
) {
    public static GameDto from(final Game game) {
        // Convert Money to minor units (cents) based on scale, for safer parsing through json
        BigDecimal amount = game.getPrice().amount();
        int scale = amount.scale();
        long minor = amount.movePointRight(scale).longValueExact();

        return new GameDto(
                game.getId().id(),
                game.getName(),
                game.getDescription(),
                game.getCategory(),
                game.getMinPlayers(),
                game.getMaxPlayers(),
                game.getImageUrl(),
                game.getUrl(),
                game.isActive(),
                minor,
                scale,
                game.getPrice().currency().getCurrencyCode()
        );
    }
}
