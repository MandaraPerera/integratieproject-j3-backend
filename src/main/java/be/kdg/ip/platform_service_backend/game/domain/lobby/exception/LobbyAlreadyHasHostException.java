package be.kdg.ip.platform_service_backend.game.domain.lobby.exception;

import be.kdg.ip.platform_service_backend.shared.exception.DomainException;

public class LobbyAlreadyHasHostException extends DomainException {
    public LobbyAlreadyHasHostException() {
        super("LOBBY_ALREADY_HAS_HOST", "The lobby already has a host");
    }
}
