package be.kdg.ip.platform_service_backend.game.domain.lobby.exception;

public class PlayerInLobbyException extends LobbyDomainException {
    public PlayerInLobbyException() {
        super("PLAYER_IN_LOBBY", "Player is already in lobby");
    }
}
