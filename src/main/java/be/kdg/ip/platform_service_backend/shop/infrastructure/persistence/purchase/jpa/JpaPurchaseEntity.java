package be.kdg.ip.platform_service_backend.shop.infrastructure.persistence.purchase.jpa;

import be.kdg.ip.platform_service_backend.shared.domain.GameId;
import be.kdg.ip.platform_service_backend.shared.domain.Money;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import be.kdg.ip.platform_service_backend.shop.domain.purchase.OrderStatus;
import be.kdg.ip.platform_service_backend.shop.domain.purchase.Purchase;
import be.kdg.ip.platform_service_backend.shop.domain.purchase.PurchaseId;
import jakarta.persistence.*;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "purchases")
@NoArgsConstructor
public class JpaPurchaseEntity {

    @Id
    private UUID id;

    @Column(nullable = false)
    private Instant placedAt;

    @Enumerated(value = EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus orderStatus;

    @Embedded
    @Column(nullable = false, precision = 19, scale = 2)
    private Money totalPrice;

    @Column(nullable = false)
    private UUID gameId;

    @Column(nullable = false)
    private UUID playerId;

    public JpaPurchaseEntity(
            UUID id,
            Instant placedAt,
            OrderStatus orderStatus,
            Money totalPrice,
            UUID gameId,
            UUID playerId
    ) {
        this.id = id;
        this.placedAt = placedAt;
        this.orderStatus = orderStatus;
        this.totalPrice = totalPrice;
        this.gameId = gameId;
        this.playerId = playerId;
    }

    public static JpaPurchaseEntity fromDomain(Purchase purchase) {
        return new JpaPurchaseEntity(
                purchase.getId().id(),
                purchase.getPlacedAt(),
                purchase.getOrderStatus(),
                purchase.getTotalPrice(),
                purchase.getGameId().id(),
                purchase.getPlayerId().id()
        );
    }

    public Purchase toDomain() {
        return new Purchase(
                new PurchaseId(id),
                placedAt,
                orderStatus,
                totalPrice,
                new GameId(gameId),
                new PlayerId(playerId)
        );
    }
}
