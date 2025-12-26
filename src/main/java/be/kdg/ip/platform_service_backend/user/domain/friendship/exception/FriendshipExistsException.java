package be.kdg.ip.platform_service_backend.user.domain.friendship.exception;

public class FriendshipExistsException extends FriendshipDomainException {
    public FriendshipExistsException() {
        super("FRIENDSHIP_EXISTS", "A friendship between these players already exists");
    }
}
