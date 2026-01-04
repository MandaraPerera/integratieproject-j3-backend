package be.kdg.ip.platform_service_backend.user.domain.player.exception;

import be.kdg.ip.platform_service_backend.shared.exception.DomainException;

public class PlayerUsernameNotFoundException extends DomainException {
    public PlayerUsernameNotFoundException(String username) {
        super("PLAYER_USERNAME_NOT_FOUND", ("Player " + username + " was not found"));
    }
}
