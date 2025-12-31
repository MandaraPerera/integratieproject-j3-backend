package be.kdg.ip.platform_service_backend.shop.application;

import be.kdg.ip.platform_service_backend.shop.domain.purchase.Purchase;
import be.kdg.ip.platform_service_backend.shop.domain.purchase.PurchaseId;
import be.kdg.ip.platform_service_backend.shop.domain.purchase.PurchaseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PurchaseAutoCancelService {

    private final PurchaseRepository purchaseRepository;

    public PurchaseAutoCancelService(PurchaseRepository purchaseRepository) {
        this.purchaseRepository = purchaseRepository;
    }

    @Transactional
    public void autoCancel(PurchaseId purchaseId) {
        final Purchase purchase = purchaseRepository.findById(purchaseId).orElseThrow(purchaseId::notFound);
        if (purchase.isPlaced()) {
            purchase.cancel();
            purchaseRepository.save(purchase);
        }
    }
}
