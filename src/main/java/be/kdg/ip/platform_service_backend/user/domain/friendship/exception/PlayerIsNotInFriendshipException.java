package be.kdg.ip.platform_service_backend.user.domain.friendship.exception;

import be.kdg.ip.platform_service_backend.shared.exception.DomainException;

public class PlayerIsNotInFriendshipException extends DomainException {
    public PlayerIsNotInFriendshipException() {
        super("PLAYER_NOT_IN_FRIENDSHIP", "Player is not part of this friendship");
    }
}
