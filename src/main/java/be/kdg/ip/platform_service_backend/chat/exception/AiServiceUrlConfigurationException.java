package be.kdg.ip.platform_service_backend.chat.exception;

import be.kdg.ip.platform_service_backend.shared.exception.ExternalServiceException;

public class AiServiceUrlConfigurationException extends ExternalServiceException {

    private static final String SERVICE_NAME = "AI Service";
    private static final String ERROR_CODE = "AI_SERVICE_URL_CONFIGURATION_ERROR";

    public AiServiceUrlConfigurationException(String message) {
        super(SERVICE_NAME, message, ERROR_CODE);
    }

    public String getErrorCode() {
        return ERROR_CODE;
    }
}
