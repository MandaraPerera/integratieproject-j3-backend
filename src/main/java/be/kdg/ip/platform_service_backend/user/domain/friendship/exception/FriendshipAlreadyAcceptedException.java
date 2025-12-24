package be.kdg.ip.platform_service_backend.user.domain.friendship.exception;

public class FriendshipAlreadyAcceptedException extends FriendshipDomainException {
    public FriendshipAlreadyAcceptedException() {
        super("FRIENDSHIP_ALREADY_ACCEPTED", "Friendship is already accepted");
    }
}
