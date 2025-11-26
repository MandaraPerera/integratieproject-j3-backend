package be.kdg.ip.platform_service_backend.user.domain;

import be.kdg.ip.platform_service_backend.game.domain.GameId;
import be.kdg.ip.platform_service_backend.game.domain.Library;
import lombok.Getter;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

@AggregateRoot
public class Player {

    @Identity
    @Getter
    private PlayerId id;

    @Getter
    private String email;

    @Getter
    private String name;
    
    @Getter
    private Library library;

    public Player() {
    }

    public Player(PlayerId id, String email, String name) {
        this.id = id;
        this.email = email;
        this.name = name;
        this.library = new Library();
    }

    public void addGameToLibrary(GameId gameId) {
        library.addGame(gameId);
    }
}
