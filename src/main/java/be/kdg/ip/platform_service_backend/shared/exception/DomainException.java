package be.kdg.ip.platform_service_backend.shared.exception;

import lombok.Getter;

public abstract class DomainException extends RuntimeException {

    @Getter
    private final String errorCode;

    protected DomainException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }
}
