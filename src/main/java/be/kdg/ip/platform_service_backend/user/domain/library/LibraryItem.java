package be.kdg.ip.platform_service_backend.user.domain.library;

import be.kdg.ip.platform_service_backend.game.domain.game.GameId;
import lombok.Getter;
import org.jmolecules.ddd.annotation.ValueObject;

import java.time.LocalDateTime;

@ValueObject
public class LibraryItem {

    @Getter
    private GameId gameId;
    @Getter
    private boolean favorite;
    @Getter
    private LocalDateTime boughtAt;

    protected LibraryItem() { }

    public LibraryItem(GameId gameId, boolean favorite, LocalDateTime boughtAt) {
        this.gameId = gameId;
        this.favorite = favorite;
        this.boughtAt = boughtAt;
    }

    public void setGameAsFavorite() {
        this.favorite = true;
    }

    public void setGameAsNotFavorite() {
        this.favorite = false;
    }
}
