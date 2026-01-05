package be.kdg.ip.platform_service_backend.chat.api.exception;

import be.kdg.ip.platform_service_backend.shared.exception.ExternalServiceException;

public class AiServiceCommunicationException extends ExternalServiceException {

    private static final String SERVICE_NAME = "AI Service";
    private static final String ERROR_CODE = "AI_SERVICE_COMMUNICATION_ERROR";

    public AiServiceCommunicationException(String message, Throwable cause) {
        super(SERVICE_NAME, message, ERROR_CODE, cause);
    }

    public String getErrorCode() {
        return ERROR_CODE;
    }
}
