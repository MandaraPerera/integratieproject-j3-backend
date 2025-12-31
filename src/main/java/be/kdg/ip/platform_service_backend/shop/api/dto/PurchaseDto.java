package be.kdg.ip.platform_service_backend.shop.api.dto;

import be.kdg.ip.platform_service_backend.shop.domain.purchase.Purchase;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record PurchaseDto(
        UUID id,
        Instant placedAt,
        String orderStatus,
        long totalPriceMinor,
        int totalPriceScale,
        String currencyCode,
        UUID gameId,
        UUID playerId
) {
    public static PurchaseDto from(Purchase purchase) {
        // Convert Money to minor units (cents) based on scale, for safer parsing through json
        BigDecimal amount = purchase.getTotalPrice().amount();
        int scale = amount.scale();
        long minor = amount.movePointRight(scale).longValueExact();

        return new PurchaseDto(
                purchase.getId().id(),
                purchase.getPlacedAt(),
                purchase.getOrderStatus().name(),
                minor,
                scale,
                purchase.getTotalPrice().currency().getCurrencyCode(),
                purchase.getGameId().id(),
                purchase.getPlayerId().id()
        );
    }
}
