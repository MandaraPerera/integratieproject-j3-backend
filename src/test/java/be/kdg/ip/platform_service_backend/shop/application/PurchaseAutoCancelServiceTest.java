package be.kdg.ip.platform_service_backend.shop.application;

import be.kdg.ip.platform_service_backend.shared.exception.NotFoundException;
import be.kdg.ip.platform_service_backend.shop.domain.purchase.Purchase;
import be.kdg.ip.platform_service_backend.shop.domain.purchase.PurchaseId;
import be.kdg.ip.platform_service_backend.shop.domain.purchase.PurchaseRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class PurchaseAutoCancelServiceTest {

    private PurchaseRepository purchaseRepository;
    private PurchaseAutoCancelService service;

    @BeforeEach
    void setUp() {
        purchaseRepository = mock(PurchaseRepository.class);
        service = new PurchaseAutoCancelService(purchaseRepository);
    }

    @Test
    void autoCancel_cancelsAndSaves_whenPurchaseIsPlaced() {
        // Arrange
        PurchaseId purchaseId = new PurchaseId(UUID.randomUUID());
        Purchase purchase = mock(Purchase.class);

        when(purchaseRepository.findById(purchaseId)).thenReturn(Optional.of(purchase));
        when(purchase.isPlaced()).thenReturn(true);

        // Act
        service.autoCancel(purchaseId);

        // Assert
        verify(purchaseRepository).findById(purchaseId);
        verify(purchase).isPlaced();
        verify(purchase).cancel();
        verify(purchaseRepository).save(purchase);
        verifyNoMoreInteractions(purchaseRepository, purchase);
    }

    @Test
    void autoCancel_doesNothing_whenPurchaseIsNotPlaced() {
        // Arrange
        PurchaseId purchaseId = new PurchaseId(UUID.randomUUID());
        Purchase purchase = mock(Purchase.class);

        when(purchaseRepository.findById(purchaseId)).thenReturn(Optional.of(purchase));
        when(purchase.isPlaced()).thenReturn(false);

        // Act
        service.autoCancel(purchaseId);

        // Assert
        verify(purchaseRepository).findById(purchaseId);
        verify(purchase).isPlaced();
        verify(purchase, never()).cancel();
        verify(purchaseRepository, never()).save(any(Purchase.class));
        verifyNoMoreInteractions(purchaseRepository, purchase);
    }

    @Test
    void autoCancel_throwsNotFound_whenPurchaseMissing() {
        // Arrange
        PurchaseId purchaseId = new PurchaseId(UUID.randomUUID());
        when(purchaseRepository.findById(purchaseId)).thenReturn(Optional.empty());

        // Act + Assert
        assertThatThrownBy(() -> service.autoCancel(purchaseId))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining(purchaseId.id().toString());

        verify(purchaseRepository).findById(purchaseId);
        verifyNoMoreInteractions(purchaseRepository);
    }
}
