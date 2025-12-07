package be.kdg.ip.platform_service_backend.game.domain.session.exception;

public class NotEnoughPlayersException extends GameSessionDomainException {
    public NotEnoughPlayersException() {
        super("NOT_ENOUGH_PLAYERS", "Not enough players to start the game.");
    }
}
