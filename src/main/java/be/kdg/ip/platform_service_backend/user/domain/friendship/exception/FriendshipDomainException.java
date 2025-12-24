package be.kdg.ip.platform_service_backend.user.domain.friendship.exception;

import lombok.Getter;

public abstract class FriendshipDomainException extends RuntimeException {

    @Getter
    private final String errorCode;

    protected FriendshipDomainException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }
}
