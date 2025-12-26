package be.kdg.ip.platform_service_backend.user.domain.friendship.exception;

public class ReceiverIsSenderException extends FriendshipDomainException {
    public ReceiverIsSenderException() {
        super("RECEIVER_IS_SENDER", "The receiver cannot be the sender of the friendship");
    }
}
