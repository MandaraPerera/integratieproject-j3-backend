package be.kdg.ip.platform_service_backend.shop.domain.purchase.exception;

public class PurchaseNotOwnedByPlayerException extends PurchaseDomainException {
    public PurchaseNotOwnedByPlayerException() {
        super("PURCHASE_NOT_OWNED_BY_PLAYER", "Purchase is not owned by this player");
    }
}
