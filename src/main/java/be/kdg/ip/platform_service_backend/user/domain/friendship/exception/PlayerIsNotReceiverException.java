package be.kdg.ip.platform_service_backend.user.domain.friendship.exception;

public class PlayerIsNotReceiverException extends FriendshipDomainException {
    public PlayerIsNotReceiverException() {
        super("PLAYER_IS_NOT_RECEIEVER", "Player is not the receiver of the friendship and cannot accept or reject it");
    }
}
