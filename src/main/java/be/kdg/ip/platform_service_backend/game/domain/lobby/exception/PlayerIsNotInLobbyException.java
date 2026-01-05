package be.kdg.ip.platform_service_backend.game.domain.lobby.exception;

import be.kdg.ip.platform_service_backend.shared.exception.DomainException;

public class PlayerIsNotInLobbyException extends DomainException {
    public PlayerIsNotInLobbyException() {
        super("PLAYER_NOT_IN_LOBBY", "The player is not in the lobby");
    }
}
