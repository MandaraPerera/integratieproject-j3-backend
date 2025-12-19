package be.kdg.ip.platform_service_backend.game.domain.lobby.exception;

public class LobbyEndedException extends LobbyDomainException {
    public LobbyEndedException() {
        super("LOBBY_ENDED", "The lobby has ended");
    }
}
