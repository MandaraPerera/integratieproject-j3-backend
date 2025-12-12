package be.kdg.ip.platform_service_backend.game.domain.lobby.exception;

public class LobbyAlreadyHasHostException extends LobbyDomainException {
    public LobbyAlreadyHasHostException() {
        super("LOBBY_ALREADY_HAS_HOST", "The lobby already has a host");
    }
}
