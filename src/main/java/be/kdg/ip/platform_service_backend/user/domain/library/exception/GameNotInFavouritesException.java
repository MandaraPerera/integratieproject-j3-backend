package be.kdg.ip.platform_service_backend.user.domain.library.exception;

import be.kdg.ip.platform_service_backend.shared.exception.DomainException;

public class GameNotInFavouritesException extends DomainException {
    public GameNotInFavouritesException() {
        super("GAME_NOT_IN_FAVOURITES", "This game is not in favourites");
    }
}
