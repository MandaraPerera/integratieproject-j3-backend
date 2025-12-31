package be.kdg.ip.platform_service_backend.shop.domain.purchase;

import be.kdg.ip.platform_service_backend.shared.domain.GameId;
import be.kdg.ip.platform_service_backend.shared.domain.Money;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PurchaseTest {

    @Test
    void place_createsActivePurchase_withPlacedStatus_andTimestamp() {
        // Arrange
        Money price = dummyMoney();
        GameId gameId = new GameId(UUID.randomUUID());
        PlayerId playerId = new PlayerId(UUID.randomUUID());

        // Act
        Purchase purchase = Purchase.place(price, gameId, playerId);

        // Assert
        assertThat(purchase.getId()).isNotNull();
        assertThat(purchase.getPlacedAt()).isNotNull();
        assertThat(purchase.getTotalPrice()).isEqualTo(price);
        assertThat(purchase.getGameId()).isEqualTo(gameId);
        assertThat(purchase.getPlayerId()).isEqualTo(playerId);

        // If your enum names differ, adjust these
        assertThat(purchase.getOrderStatus().name()).isEqualTo("PLACED");
    }

    @Test
    void cancel_setsOrderStatusToCancelled() {
        Purchase p = Purchase.place(dummyMoney(), new GameId(UUID.randomUUID()), new PlayerId(UUID.randomUUID()));

        p.cancel();

        assertThat(p.getOrderStatus().name()).isEqualTo("CANCELED");
    }

    @Test
    void complete_setsOrderStatusToCompleted() {
        Purchase p = Purchase.place(dummyMoney(), new GameId(UUID.randomUUID()), new PlayerId(UUID.randomUUID()));

        p.complete();

        assertThat(p.getOrderStatus().name()).isEqualTo("COMPLETED");
    }

    @Test
    void constructor_validatesRequiredFields() {
        assertThatThrownBy(() -> new Purchase(
                null,
                null,
                null,
                null,
                null,
                null
        )).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void isNotOwnedPlayer_returnsFalse_whenSamePlayer() {
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        Purchase p = Purchase.place(dummyMoney(), new GameId(UUID.randomUUID()), playerId);

        boolean result = p.isNotOwnedPlayer(playerId);

        assertThat(result).isFalse();
    }

    @Test
    void isNotOwnedPlayer_returnsTrue_whenDifferentPlayer() {
        PlayerId owner = new PlayerId(UUID.randomUUID());
        PlayerId other = new PlayerId(UUID.randomUUID());
        Purchase p = Purchase.place(dummyMoney(), new GameId(UUID.randomUUID()), owner);

        boolean result = p.isNotOwnedPlayer(other);

        assertThat(result).isTrue();
    }

    @Test
    void isPlaced_returnsTrue_forNewPurchase_andFalseAfterTransitions() {
        Purchase p = Purchase.place(dummyMoney(), new GameId(UUID.randomUUID()), new PlayerId(UUID.randomUUID()));

        assertThat(p.isPlaced()).isTrue();
        assertThat(p.isCanceled()).isFalse();
        assertThat(p.isCompleted()).isFalse();

        p.cancel();
        assertThat(p.isPlaced()).isFalse();
        assertThat(p.isCanceled()).isTrue();
        assertThat(p.isCompleted()).isFalse();

        // new purchase for complete path
        Purchase p2 = Purchase.place(dummyMoney(), new GameId(UUID.randomUUID()), new PlayerId(UUID.randomUUID()));
        p2.complete();
        assertThat(p2.isPlaced()).isFalse();
        assertThat(p2.isCanceled()).isFalse();
        assertThat(p2.isCompleted()).isTrue();
    }

    private static Money dummyMoney() {
        return new Money(BigDecimal.valueOf(19.99), Currency.getInstance("EUR"));
    }
}
