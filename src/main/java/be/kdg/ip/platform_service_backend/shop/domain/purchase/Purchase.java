package be.kdg.ip.platform_service_backend.shop.domain.purchase;

import be.kdg.ip.platform_service_backend.shared.domain.GameId;
import be.kdg.ip.platform_service_backend.shared.domain.Money;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import lombok.Getter;
import org.jmolecules.ddd.annotation.Entity;
import org.jmolecules.ddd.annotation.Identity;
import org.springframework.util.Assert;

import java.time.Instant;

@Getter
@Entity
public class Purchase {

    @Identity
    private final PurchaseId id;
    private final Instant placedAt;
    private OrderStatus orderStatus;
    private final Money totalPrice;
    private final GameId gameId;
    private final PlayerId playerId;

    public Purchase(
            PurchaseId id, Instant placedAt, OrderStatus orderStatus,
            Money totalPrice, GameId gameId, PlayerId playerId
    ) {
        Assert.notNull(id, "PurchaseId cannot be null");
        Assert.notNull(placedAt, "PlacedAt cannot be null");
        Assert.notNull(orderStatus, "OrderStatus cannot be null");
        Assert.notNull(totalPrice, "TotalPrice cannot be null");
        Assert.notNull(gameId, "GameId cannot be null");
        Assert.notNull(playerId, "PlayerId cannot be null");

        this.id = id;
        this.placedAt = placedAt;
        this.orderStatus = orderStatus;
        this.totalPrice = totalPrice;
        this.gameId = gameId;
        this.playerId = playerId;
    }

    public static Purchase place(Money totalPrice, GameId gameId, PlayerId playerId) {
        return new Purchase(
                PurchaseId.create(),
                Instant.now(),
                OrderStatus.PLACED,
                totalPrice,
                gameId,
                playerId
        );
    }

    public void cancel() {
        orderStatus = OrderStatus.CANCELED;
    }

    public void complete() {
        orderStatus = OrderStatus.COMPLETED;
    }

    public boolean isNotOwnedPlayer(PlayerId playerId) {
        return !this.playerId.equals(playerId);
    }

    public boolean isCompleted() {
        return orderStatus == OrderStatus.COMPLETED;
    }

    public boolean isCanceled() {
        return orderStatus == OrderStatus.CANCELED;
    }

    public boolean isPlaced() {
        return orderStatus == OrderStatus.PLACED;
    }
}
