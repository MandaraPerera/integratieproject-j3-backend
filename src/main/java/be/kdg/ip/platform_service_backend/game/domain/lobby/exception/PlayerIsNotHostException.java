package be.kdg.ip.platform_service_backend.game.domain.lobby.exception;

public class PlayerIsNotHostException extends LobbyDomainException {
    public PlayerIsNotHostException() {
        super("PLAYER_IS_NOT_HOST", "Player is not host of the lobby");
    }
}
