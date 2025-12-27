package be.kdg.ip.platform_service_backend.shop.api.dto;

import be.kdg.ip.platform_service_backend.shop.domain.purchase.Purchase;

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
        int pricePrecision = purchase.getTotalPrice().amount().precision();
        long priceMinor = purchase.getTotalPrice().amount().movePointRight(pricePrecision).longValueExact();

        return new PurchaseDto(
                purchase.getId().id(),
                purchase.getPlacedAt(),
                purchase.getOrderStatus().name(),
                priceMinor,
                pricePrecision,
                purchase.getTotalPrice().currency().getCurrencyCode(),
                purchase.getGameId().id(),
                purchase.getPlayerId().id()
        );
    }
}
