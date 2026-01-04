package be.kdg.ip.platform_service_backend.shop.domain.purchase.exception;

import be.kdg.ip.platform_service_backend.shared.exception.DomainException;

public class PurchaseAlreadyCanceledException extends DomainException {
    public PurchaseAlreadyCanceledException() {
        super("PURCHASE_ALREADY_CANCELED", "This purchase has already been canceled");
    }
}
