package be.kdg.ip.platform_service_backend.user.domain.friendship.exception;

import be.kdg.ip.platform_service_backend.shared.exception.DomainException;

public class PlayerIsNotReceiverException extends DomainException {
    public PlayerIsNotReceiverException() {
        super("PLAYER_IS_NOT_RECEIVER", "Player is not the receiver of the friendship and cannot accept or reject it");
    }
}
