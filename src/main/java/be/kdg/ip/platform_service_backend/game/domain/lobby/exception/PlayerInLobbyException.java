package be.kdg.ip.platform_service_backend.game.domain.lobby.exception;

import be.kdg.ip.platform_service_backend.shared.exception.DomainException;

public class PlayerInLobbyException extends DomainException {
    public PlayerInLobbyException() {
        super("PLAYER_IN_LOBBY", "Player is already in lobby");
    }
}
