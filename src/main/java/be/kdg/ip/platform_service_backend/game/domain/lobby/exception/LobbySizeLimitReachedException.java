package be.kdg.ip.platform_service_backend.game.domain.lobby.exception;

public class LobbySizeLimitReachedException extends LobbyDomainException {
    public LobbySizeLimitReachedException() {
        super("LOBBY_SIZE_LIMIT", "Lobby size limit has been reached");
    }
}
