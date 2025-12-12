package be.kdg.ip.platform_service_backend.game.domain.lobby.exception;

public class PlayerIsNotInLobbyException extends LobbyDomainException {
    public PlayerIsNotInLobbyException() {
        super("PLAYER_NOT_IN_LOBBY", "The player is not in the lobby");
    }
}
