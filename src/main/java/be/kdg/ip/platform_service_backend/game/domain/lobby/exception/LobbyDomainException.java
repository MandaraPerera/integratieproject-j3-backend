package be.kdg.ip.platform_service_backend.game.domain.lobby.exception;

import lombok.Getter;

public abstract class LobbyDomainException extends RuntimeException {

    @Getter
    private final String errorCode;

    protected LobbyDomainException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }
}
