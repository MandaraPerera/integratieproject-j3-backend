package be.kdg.ip.platform_service_backend.user.domain.friendship.exception;

import be.kdg.ip.platform_service_backend.shared.exception.DomainException;

public class ReceiverIsSenderException extends DomainException {
    public ReceiverIsSenderException() {
        super("RECEIVER_IS_SENDER", "The receiver cannot be the sender of the friendship");
    }
}
