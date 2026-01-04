package be.kdg.ip.platform_service_backend.shop.application;

import be.kdg.ip.platform_service_backend.game.GameContext;
import be.kdg.ip.platform_service_backend.shared.domain.GameId;
import be.kdg.ip.platform_service_backend.shared.domain.Money;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import be.kdg.ip.platform_service_backend.shop.domain.purchase.Purchase;
import be.kdg.ip.platform_service_backend.shop.domain.purchase.PurchaseRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@Testcontainers
@SpringBootTest
@Transactional
class PurchaseServiceIT {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17.6-alpine");

    @Autowired
    PurchaseService purchaseService;

    @Autowired
    PurchaseRepository purchaseRepository;

    @MockitoBean
    GameContext gameContext;

    @Test
    void place_persistsPurchase_andFindByIdReturnsIt() {
        // Arrange
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        GameId gameId = new GameId(UUID.randomUUID());
        Money price = realMoneyForJpa();

        when(gameContext.getGamePrice(gameId)).thenReturn(price);

        // Act
        Purchase placed = purchaseService.place(gameId, playerId);

        // Assert
        Purchase reloaded = purchaseRepository.findById(placed.getId()).orElseThrow();
        assertThat(reloaded.getId()).isEqualTo(placed.getId());
        assertThat(reloaded.getPlayerId()).isEqualTo(playerId);
        assertThat(reloaded.getGameId()).isEqualTo(gameId);
        assertThat(reloaded.getTotalPrice()).isNotNull();
    }

    private static Money realMoneyForJpa() {
        return new Money(BigDecimal.valueOf(19.99), Currency.getInstance("EUR"));
    }
}
