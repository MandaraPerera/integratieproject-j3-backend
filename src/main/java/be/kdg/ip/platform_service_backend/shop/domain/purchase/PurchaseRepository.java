package be.kdg.ip.platform_service_backend.shop.domain.purchase;

import org.jmolecules.ddd.annotation.Repository;

import java.util.Optional;

@Repository
public interface PurchaseRepository {
    void save(Purchase purchase);

    Optional<Purchase> findById(PurchaseId purchaseId);
}
