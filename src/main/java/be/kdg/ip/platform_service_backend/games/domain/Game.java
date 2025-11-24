package be.kdg.ip.platform_service_backend.games.domain;

import lombok.Getter;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

@AggregateRoot
public class Game {
    @Identity
    @Getter
    public GameId gameId;
    @Getter
    public String name;
    @Getter
    public String description;
    @Getter
    public String image;
    @Getter
    public String url;

    public Game() {
    }

    public Game(GameId gameId, String name, String description, String image, String url) {
        this.gameId = gameId;
        this.name = name;
        this.description = description;
        this.image = image;
        this.url = url;
    }
}
