package be.kdg.ip.platform_service_backend.game.exception;

import org.springframework.security.access.AccessDeniedException;

public class PlayerIsNotHostException extends AccessDeniedException {
    public PlayerIsNotHostException(String message) {
        super(message);
    }
}
