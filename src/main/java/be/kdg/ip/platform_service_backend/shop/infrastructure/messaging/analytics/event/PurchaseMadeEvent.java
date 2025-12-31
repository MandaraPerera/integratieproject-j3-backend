package be.kdg.ip.platform_service_backend.shop.infrastructure.messaging.analytics.event;

import be.kdg.ip.platform_service_backend.game.domain.game.Game;
import be.kdg.ip.platform_service_backend.shop.domain.purchase.Purchase;
import be.kdg.ip.platform_service_backend.user.domain.player.Player;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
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
    public static PurchaseMadeEvent from(Purchase purchase, Player player, Game game){
        return new PurchaseMadeEvent(
                Instant.now(),
                purchase.getId().id(),
                purchase.getPlayerId().id(),
                player.getCountry().name(),
                player.getBirthDate(),
                game.getId().id(),
                game.getName(),
                game.getCategory(),
                purchase.getTotalPrice().amount(),
                purchase.getTotalPrice().currency().getCurrencyCode()
        );
    }
}
