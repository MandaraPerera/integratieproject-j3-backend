package be.kdg.ip.platform_service_backend.chat.exception;

import be.kdg.ip.platform_service_backend.shared.exception.ExternalServiceException;

public class AiServiceNullResponseException extends ExternalServiceException {

    private static final String SERVICE_NAME = "AI Service";
    private static final String ERROR_CODE = "AI_SERVICE_NULL_RESPONSE";

    public AiServiceNullResponseException(String message) {
        super(SERVICE_NAME, message, ERROR_CODE);
    }

    public String getErrorCode() {
        return ERROR_CODE;
    }
}
