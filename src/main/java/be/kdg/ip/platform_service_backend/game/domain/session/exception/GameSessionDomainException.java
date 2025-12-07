package be.kdg.ip.platform_service_backend.game.domain.session.exception;

import lombok.Getter;

public abstract class GameSessionDomainException extends RuntimeException {

    @Getter
    private final String errorCode;

    public GameSessionDomainException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }
}
