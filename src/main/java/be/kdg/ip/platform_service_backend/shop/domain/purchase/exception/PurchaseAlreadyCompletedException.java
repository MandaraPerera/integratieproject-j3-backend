package be.kdg.ip.platform_service_backend.shop.domain.purchase.exception;

import be.kdg.ip.platform_service_backend.shared.exception.DomainException;

public class PurchaseAlreadyCompletedException extends DomainException {
    public PurchaseAlreadyCompletedException() {
        super("PURCHASE_ALREADY_COMPLETED", "This purchase has already been completed");
    }
}
