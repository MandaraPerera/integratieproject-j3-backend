package be.kdg.ip.platform_service_backend.game.domain.game.exceptions;

import lombok.Getter;

public abstract class GameDomainException extends RuntimeException {

    @Getter
    private final String errorCode;

    public GameDomainException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }
}
