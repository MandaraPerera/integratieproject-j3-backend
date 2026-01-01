package be.kdg.ip.platform_service_backend.shop.infrastructure.messaging.analytics.event;

import be.kdg.ip.platform_service_backend.shared.dto.PurchaseGameDto;
import be.kdg.ip.platform_service_backend.shared.dto.PurchasePlayerDto;
import be.kdg.ip.platform_service_backend.shop.domain.purchase.Purchase;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record PurchaseMadeEvent(
        Instant timestamp,
        UUID purchaseId,
        UUID playerId,
        String country,
        LocalDate birthdate,
        UUID gameId,
        String gameName,
        String gameCategory,
        BigDecimal amount,
        String currency
) {
    public static PurchaseMadeEvent from(Purchase purchase, PurchasePlayerDto player, PurchaseGameDto game){
        return new PurchaseMadeEvent(
                Instant.now(),
                purchase.getId().id(),
                purchase.getPlayerId().id(),
                player.country(),
                player.birthdate(),
                purchase.getGameId().id(),
                game.name(),
                game.category(),
                purchase.getTotalPrice().amount(),
                purchase.getTotalPrice().currency().getCurrencyCode()
        );
    }
}
