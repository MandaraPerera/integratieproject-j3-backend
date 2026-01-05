package be.kdg.ip.platform_service_backend.user.domain.friendship.exception;

import be.kdg.ip.platform_service_backend.shared.exception.DomainException;

public class FriendshipExistsException extends DomainException {
    public FriendshipExistsException() {
        super("FRIENDSHIP_EXISTS", "A friendship between these players already exists");
    }
}
