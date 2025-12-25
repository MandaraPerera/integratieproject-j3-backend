package be.kdg.ip.platform_service_backend.user.domain.player.exception;

public class PlayerUsernameNotFoundException extends PlayerDomainException {
    public PlayerUsernameNotFoundException(String username) {
        super("PLAYER_USERNAME_NOT_FOUND", ("Player " + username + " was not found"));
    }
}
