package be.kdg.ip.platform_service_backend.user.domain.friendship.exception;

import be.kdg.ip.platform_service_backend.shared.exception.DomainException;

public class FriendshipAlreadyAcceptedException extends DomainException {
    public FriendshipAlreadyAcceptedException() {
        super("FRIENDSHIP_ALREADY_ACCEPTED", "Friendship is already accepted");
    }
}
