package be.kdg.ip.platform_service_backend.user.domain.friendship.exception;

public class PlayerIsNotInFriendshipException extends FriendshipDomainException {
    public PlayerIsNotInFriendshipException() {
        super("PLAYER_NOT_IN_FRIENDSHIP", "Player is not part of this friendship");
    }
}
