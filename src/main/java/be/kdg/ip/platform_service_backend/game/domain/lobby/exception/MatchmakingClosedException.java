package be.kdg.ip.platform_service_backend.game.domain.lobby.exception;

public class MatchmakingClosedException extends LobbyDomainException {
    public MatchmakingClosedException() {
        super("MATCHMAKING_CLOSED", "Matchmaking is closed");
    }
}
