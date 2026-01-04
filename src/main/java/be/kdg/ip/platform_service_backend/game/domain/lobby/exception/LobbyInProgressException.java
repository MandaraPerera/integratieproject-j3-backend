package be.kdg.ip.platform_service_backend.game.domain.lobby.exception;

import be.kdg.ip.platform_service_backend.shared.exception.DomainException;

public class LobbyInProgressException extends DomainException {
    public LobbyInProgressException() {
        super("LOBBY_IN_PROGRESS", "Lobby is in progress");
    }
}
