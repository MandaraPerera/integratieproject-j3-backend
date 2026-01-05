package be.kdg.ip.platform_service_backend.game.domain.lobby.exception;

import be.kdg.ip.platform_service_backend.shared.exception.DomainException;

public class LobbyEndedException extends DomainException {
    public LobbyEndedException() {
        super("LOBBY_ENDED", "The lobby has ended");
    }
}
