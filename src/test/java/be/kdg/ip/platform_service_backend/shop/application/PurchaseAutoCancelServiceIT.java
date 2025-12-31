package be.kdg.ip.platform_service_backend.shop.application;

import be.kdg.ip.platform_service_backend.shared.domain.GameId;
import be.kdg.ip.platform_service_backend.shared.domain.Money;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import be.kdg.ip.platform_service_backend.shared.exception.NotFoundException;
import be.kdg.ip.platform_service_backend.shop.domain.purchase.OrderStatus;
import be.kdg.ip.platform_service_backend.shop.domain.purchase.Purchase;
import be.kdg.ip.platform_service_backend.shop.domain.purchase.PurchaseId;
import be.kdg.ip.platform_service_backend.shop.domain.purchase.PurchaseRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@Testcontainers
@SpringBootTest
@Transactional
@TestPropertySource(properties = {
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class PurchaseAutoCancelServiceIT {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17.6-alpine");

    @Autowired
    PurchaseAutoCancelService service;

    @Autowired
    PurchaseRepository purchaseRepository;

    @Autowired
    EntityManager entityManager;

    @Test
    void autoCancel_cancelsAndPersists_whenPurchaseIsPlaced() {
        // Arrange
        Purchase purchase = Purchase.place(
                new Money(BigDecimal.valueOf(9.99), Currency.getInstance("EUR")),
                new GameId(UUID.randomUUID()),
                new PlayerId(UUID.randomUUID())
        );
        purchaseRepository.save(purchase);
        flushAndClear();

        // Act
        service.autoCancel(purchase.getId());
        flushAndClear();

        // Assert
        Purchase reloaded = purchaseRepository.findById(purchase.getId()).orElseThrow();
        assertThat(reloaded.getOrderStatus()).isEqualTo(OrderStatus.CANCELED);
    }

    @Test
    void autoCancel_doesNothing_whenPurchaseNotPlaced() {
        // Arrange
        Purchase purchase = Purchase.place(
                new Money(BigDecimal.valueOf(9.99), Currency.getInstance("EUR")),
                new GameId(UUID.randomUUID()),
                new PlayerId(UUID.randomUUID())
        );
        purchase.complete();
        purchaseRepository.save(purchase);
        flushAndClear();

        // Act
        service.autoCancel(purchase.getId());
        flushAndClear();

        // Assert
        Purchase reloaded = purchaseRepository.findById(purchase.getId()).orElseThrow();
        assertThat(reloaded.getOrderStatus()).isEqualTo(OrderStatus.COMPLETED);
    }

    @Test
    void autoCancel_throwsNotFound_whenPurchaseMissing() {
        PurchaseId missing = new PurchaseId(UUID.randomUUID());

        assertThatThrownBy(() -> service.autoCancel(missing))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining(missing.id().toString());
    }

    private void flushAndClear() {
        entityManager.flush();
        entityManager.clear();
    }
}
