package be.kdg.ip.platform_service_backend.shop.application;

import be.kdg.ip.platform_service_backend.game.GameContext;
import be.kdg.ip.platform_service_backend.shared.domain.GameId;
import be.kdg.ip.platform_service_backend.shared.domain.Money;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import be.kdg.ip.platform_service_backend.shared.dto.PurchaseGameDto;
import be.kdg.ip.platform_service_backend.shared.dto.PurchasePlayerDto;
import be.kdg.ip.platform_service_backend.shared.exception.NotFoundException;
import be.kdg.ip.platform_service_backend.shop.domain.purchase.Purchase;
import be.kdg.ip.platform_service_backend.shop.domain.purchase.PurchaseId;
import be.kdg.ip.platform_service_backend.shop.domain.purchase.PurchaseRepository;
import be.kdg.ip.platform_service_backend.shop.domain.purchase.exception.GameAlreadyOwnedByPlayerException;
import be.kdg.ip.platform_service_backend.shop.domain.purchase.exception.PurchaseNotOwnedByPlayerException;
import be.kdg.ip.platform_service_backend.shop.infrastructure.messaging.analytics.publisher.PurchaseMadePublisher;
import be.kdg.ip.platform_service_backend.user.UserContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Currency;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class PurchaseServiceTest {

    private PurchaseRepository purchaseRepository;
    private PurchaseCancelScheduler purchaseCancelScheduler;
    private GameContext gameContext;
    private UserContext userContext;
    private PurchaseService purchaseService;
    private PurchaseMadePublisher purchaseMadePublisher;

    @BeforeEach
    void setUp() {
        purchaseRepository = mock(PurchaseRepository.class);
        purchaseCancelScheduler = mock(PurchaseCancelScheduler.class);
        gameContext = mock(GameContext.class);
        userContext = mock(UserContext.class);
        purchaseMadePublisher = mock(PurchaseMadePublisher.class);
        purchaseService = new PurchaseService(
                purchaseRepository,
                purchaseCancelScheduler,
                gameContext,
                userContext,
                purchaseMadePublisher
        );
    }

    @Test
    void findById_returnsPurchase_whenOwnedByPlayer() {
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        Purchase purchase = Purchase.place(mock(Money.class), new GameId(UUID.randomUUID()), playerId);
        PurchaseId purchaseId = purchase.getId();

        when(purchaseRepository.findById(purchaseId)).thenReturn(Optional.of(purchase));

        Purchase found = purchaseService.findById(purchaseId, playerId);

        assertThat(found).isSameAs(purchase);
        verify(purchaseRepository).findById(purchaseId);
        verifyNoMoreInteractions(purchaseRepository, gameContext);
    }

    @Test
    void findById_throwsNotFound_whenMissing() {
        PurchaseId purchaseId = mock(PurchaseId.class);
        NotFoundException nf = new NotFoundException("Purchase not found");
        when(purchaseId.notFound()).thenReturn(nf);
        when(purchaseRepository.findById(purchaseId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> purchaseService.findById(purchaseId, new PlayerId(UUID.randomUUID())))
                .isSameAs(nf);

        verify(purchaseRepository).findById(purchaseId);
        verifyNoMoreInteractions(purchaseRepository, gameContext);
    }

    @Test
    void findById_throws_whenPurchaseNotOwnedByPlayer() {
        PlayerId actualOwner = new PlayerId(UUID.randomUUID());
        PlayerId other = new PlayerId(UUID.randomUUID());
        Purchase purchase = Purchase.place(mock(Money.class), new GameId(UUID.randomUUID()), actualOwner);

        when(purchaseRepository.findById(purchase.getId())).thenReturn(Optional.of(purchase));

        assertThatThrownBy(() -> purchaseService.findById(purchase.getId(), other))
                .isInstanceOf(PurchaseNotOwnedByPlayerException.class);

        verify(purchaseRepository).findById(purchase.getId());
        verifyNoMoreInteractions(purchaseRepository, gameContext);
    }

    @Test
    void place_throws_whenGameAlreadyOwnedByPlayer() {
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        GameId gameId = new GameId(UUID.randomUUID());

        when(purchaseRepository.isGameOwnedByPlayer(playerId, gameId)).thenReturn(true);

        assertThatThrownBy(() -> purchaseService.place(gameId, playerId))
                .isInstanceOf(GameAlreadyOwnedByPlayerException.class);

        verify(purchaseRepository).isGameOwnedByPlayer(playerId, gameId);
        verifyNoMoreInteractions(purchaseRepository, gameContext);
    }

    @Test
    void place_savesPurchase_withPriceFromGameContext() {
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        GameId gameId = new GameId(UUID.randomUUID());
        Money price = mock(Money.class);

        when(purchaseRepository.isGameOwnedByPlayer(playerId, gameId)).thenReturn(false);
        when(gameContext.getGamePrice(gameId)).thenReturn(price);

        purchaseService.place(gameId, playerId);

        ArgumentCaptor<Purchase> captor = ArgumentCaptor.forClass(Purchase.class);
        verify(purchaseRepository).save(captor.capture());

        Purchase saved = captor.getValue();
        assertThat(saved.getGameId()).isEqualTo(gameId);
        assertThat(saved.getPlayerId()).isEqualTo(playerId);
        assertThat(saved.getTotalPrice()).isEqualTo(price);

        verify(purchaseRepository).isGameOwnedByPlayer(playerId, gameId);
        verify(gameContext).getGamePrice(gameId);
        verifyNoMoreInteractions(purchaseRepository, gameContext);
    }

    @Test
    void cancel_updatesStatus_andPersists() {
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        Purchase purchase = Purchase.place(mock(Money.class), new GameId(UUID.randomUUID()), playerId);

        when(purchaseRepository.findById(purchase.getId())).thenReturn(Optional.of(purchase));

        purchaseService.cancel(purchase.getId(), playerId);

        verify(purchaseRepository).save(purchase);
        assertThat(purchase.getOrderStatus()).isNotNull();
    }

    @Test
    void complete_updatesStatus_andPersists() {
        //Arrange
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        GameId gameId =  new GameId(UUID.randomUUID());
        Purchase purchase = Purchase.place(dummyMoney(), gameId, playerId);

        when(purchaseRepository.findById(purchase.getId())).thenReturn(Optional.of(purchase));

        PurchasePlayerDto playerDto = new PurchasePlayerDto("BE", LocalDate.of(2000, 1, 1));
        PurchaseGameDto gameDto = new PurchaseGameDto("Tic Tac Toe", "strategy");

        when(userContext.getCountryAndBirthdate(playerId)).thenReturn(playerDto);
        when(gameContext.getNameAndCategory(gameId)).thenReturn(gameDto);

        //Act
        purchaseService.complete(purchase.getId(), playerId);

        //Assert
        verify(userContext).addGameToPlayer(playerId, gameId);
        verify(userContext).getCountryAndBirthdate(playerId);
        verify(gameContext).getNameAndCategory(gameId);
        verify(purchaseMadePublisher).publishPurchaseMadeEvent(any());
        verify(purchaseRepository).save(purchase);
        assertThat(purchase.getOrderStatus()).isNotNull();
    }

    private static Money dummyMoney() {
        return new Money(BigDecimal.valueOf(19.99), Currency.getInstance("EUR"));
    }
}
