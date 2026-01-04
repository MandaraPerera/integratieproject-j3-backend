package be.kdg.ip.platform_service_backend.shared.exception;

import lombok.Getter;

public abstract class ExternalServiceException extends RuntimeException {

    @Getter
    private final String serviceName;

    protected ExternalServiceException(String serviceName, String message) {
        super(message);
        this.serviceName = serviceName;
    }

    protected ExternalServiceException(String serviceName, String message, Throwable cause) {
        super(message, cause);
        this.serviceName = serviceName;
    }
}

