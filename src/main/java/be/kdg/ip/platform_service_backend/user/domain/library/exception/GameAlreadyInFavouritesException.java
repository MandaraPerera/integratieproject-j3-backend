package be.kdg.ip.platform_service_backend.user.domain.library.exception;

import be.kdg.ip.platform_service_backend.shared.exception.DomainException;

public class GameAlreadyInFavouritesException extends DomainException {
    public GameAlreadyInFavouritesException() {
        super("GAME_ALREADY_FAVOURITE", "This game is already favourite");
    }
}
