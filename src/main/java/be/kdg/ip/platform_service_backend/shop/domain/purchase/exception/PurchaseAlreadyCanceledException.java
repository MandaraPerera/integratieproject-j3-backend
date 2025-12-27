package be.kdg.ip.platform_service_backend.shop.domain.purchase.exception;

public class PurchaseAlreadyCanceledException extends PurchaseDomainException {
    public PurchaseAlreadyCanceledException() {
        super("PURCHASE_ALREADY_CANCELED", "This purchase has already been canceled");
    }
}
