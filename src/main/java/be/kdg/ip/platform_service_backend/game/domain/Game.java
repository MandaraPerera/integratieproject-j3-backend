package be.kdg.ip.platform_service_backend.game.domain;

import lombok.Getter;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

@Getter
@AggregateRoot
public class Game {

    @Identity
    private GameId gameId;
    private String name;
    private String description;
    private String image;
    private String url;
    private boolean active;

    public Game() {
    }

    public Game(GameId gameId, String name, String description, String image, String url, boolean active) {
        this.gameId = gameId;
        this.name = name;
        this.description = description;
        this.image = image;
        this.url = url;
        this.active = active;
    }
}
