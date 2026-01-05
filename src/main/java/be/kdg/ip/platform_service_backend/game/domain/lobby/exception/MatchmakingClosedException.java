package be.kdg.ip.platform_service_backend.game.domain.lobby.exception;

import be.kdg.ip.platform_service_backend.shared.exception.DomainException;

public class MatchmakingClosedException extends DomainException {
    public MatchmakingClosedException() {
        super("MATCHMAKING_CLOSED", "Matchmaking is closed");
    }
}
