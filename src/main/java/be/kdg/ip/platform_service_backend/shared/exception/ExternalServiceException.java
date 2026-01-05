package be.kdg.ip.platform_service_backend.shared.exception;

import lombok.Getter;

public abstract class ExternalServiceException extends RuntimeException {

    @Getter
    private final String serviceName;

    @Getter
    private final String errorCode;

    protected ExternalServiceException(String serviceName, String message, String errorCode) {
        super(message);
        this.serviceName = serviceName;
        this.errorCode = errorCode;
    }

    protected ExternalServiceException(String serviceName, String message, String errorCode, Throwable cause) {
        super(message, cause);
        this.serviceName = serviceName;
        this.errorCode = errorCode;
    }
}
