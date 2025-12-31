package be.kdg.ip.platform_service_backend.shop.domain.purchase;

import be.kdg.ip.platform_service_backend.shared.domain.GameId;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import org.jmolecules.ddd.annotation.Repository;

import java.util.Optional;

@Repository
public interface PurchaseRepository {
    void save(Purchase purchase);

    Optional<Purchase> findById(PurchaseId purchaseId);

    boolean isGameOwnedByPlayer(PlayerId playerId, GameId gameId);
}
