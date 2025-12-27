package be.kdg.ip.platform_service_backend.shop.infrastructure.persistence.purchase;

import be.kdg.ip.platform_service_backend.shared.domain.GameId;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import be.kdg.ip.platform_service_backend.shop.domain.purchase.OrderStatus;
import be.kdg.ip.platform_service_backend.shop.domain.purchase.Purchase;
import be.kdg.ip.platform_service_backend.shop.domain.purchase.PurchaseId;
import be.kdg.ip.platform_service_backend.shop.domain.purchase.PurchaseRepository;
import be.kdg.ip.platform_service_backend.shop.infrastructure.persistence.purchase.jpa.JpaPurchaseEntity;
import be.kdg.ip.platform_service_backend.shop.infrastructure.persistence.purchase.jpa.JpaPurchaseRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class DbPurchaseRepository implements PurchaseRepository {

    private final JpaPurchaseRepository jpaPurchaseRepository;

    public DbPurchaseRepository(JpaPurchaseRepository jpaPurchaseRepository) {
        this.jpaPurchaseRepository = jpaPurchaseRepository;
    }

    @Override
    public void save(Purchase purchase) {
        JpaPurchaseEntity jpaPurchaseEntity = JpaPurchaseEntity.fromDomain(purchase);
        jpaPurchaseRepository.save(jpaPurchaseEntity);
    }

    @Override
    public Optional<Purchase> findById(PurchaseId purchaseId) {
        return jpaPurchaseRepository.findById(purchaseId.id())
                .map(JpaPurchaseEntity::toDomain);
    }

    @Override
    public boolean isGameOwnedByPlayer(PlayerId playerId, GameId gameId) {
        return jpaPurchaseRepository.existsByPlayerIdAndGameIdAndOrderStatus(
                playerId.id(), gameId.id(), OrderStatus.COMPLETED
        );
    }
}
