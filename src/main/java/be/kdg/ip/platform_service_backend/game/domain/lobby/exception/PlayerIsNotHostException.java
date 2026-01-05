package be.kdg.ip.platform_service_backend.game.domain.lobby.exception;

import be.kdg.ip.platform_service_backend.shared.exception.DomainException;

public class PlayerIsNotHostException extends DomainException {
    public PlayerIsNotHostException() {
        super("PLAYER_IS_NOT_HOST", "Player is not host of the lobby");
    }
}
