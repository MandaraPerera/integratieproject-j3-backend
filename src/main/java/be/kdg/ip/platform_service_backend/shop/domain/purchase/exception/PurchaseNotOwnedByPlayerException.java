package be.kdg.ip.platform_service_backend.shop.domain.purchase.exception;

import be.kdg.ip.platform_service_backend.shared.exception.DomainException;

public class PurchaseNotOwnedByPlayerException extends DomainException {
    public PurchaseNotOwnedByPlayerException() {
        super("PURCHASE_NOT_OWNED_BY_PLAYER", "Purchase is not owned by this player");
    }
}
