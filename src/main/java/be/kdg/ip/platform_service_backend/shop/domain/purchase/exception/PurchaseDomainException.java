package be.kdg.ip.platform_service_backend.shop.domain.purchase.exception;

import lombok.Getter;

public abstract class PurchaseDomainException extends RuntimeException {

    @Getter
    private final String errorCode;

    public PurchaseDomainException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }
}
