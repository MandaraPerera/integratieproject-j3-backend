package be.kdg.ip.platform_service_backend.user.domain.player.exception;

import lombok.Getter;

public abstract class PlayerDomainException extends RuntimeException {

    @Getter
    private final String errorCode;

    public PlayerDomainException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }
}
