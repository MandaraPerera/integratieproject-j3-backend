package be.kdg.ip.platform_service_backend.shop.domain.purchase.exception;

public class PurchaseAlreadyCompletedException extends PurchaseDomainException {
    public PurchaseAlreadyCompletedException() {
        super("PURCHASE_ALREADY_COMPLETED", "This purchase has already been completed");
    }
}
