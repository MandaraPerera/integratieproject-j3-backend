package be.kdg.ip.platform_service_backend.game.domain.lobby.exception;

import be.kdg.ip.platform_service_backend.shared.exception.DomainException;

public class LobbySizeLimitReachedException extends DomainException {
    public LobbySizeLimitReachedException() {
        super("LOBBY_SIZE_LIMIT", "Lobby size limit has been reached");
    }
}
