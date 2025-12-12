package be.kdg.ip.platform_service_backend.game.domain.lobby.exception;

public class PlayerAlreadyInActiveLobbyException extends LobbyDomainException {
    public PlayerAlreadyInActiveLobbyException() {
        super("PLAYER_IN_ACTIVE_LOBBY", "Player is already in an active lobby");
    }
}
