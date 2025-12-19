package be.kdg.ip.platform_service_backend.game.domain.lobby.exception;

public class LobbyInProgressException extends LobbyDomainException {
    public LobbyInProgressException() {
        super("LOBBY_IN_PROGRESS", "Lobby is in progress");
    }
}
