package be.kdg.ip.platform_service_backend.game.domain.lobby.exception;

import be.kdg.ip.platform_service_backend.shared.exception.DomainException;

public class PlayerAlreadyInActiveLobbyException extends DomainException {
    public PlayerAlreadyInActiveLobbyException() {
        super("PLAYER_IN_ACTIVE_LOBBY", "Player is already in an active lobby");
    }
}
