package be.kdg.ip.platform_service_backend.games.infrastructure.jpa;

import be.kdg.ip.platform_service_backend.games.domain.Game;
import be.kdg.ip.platform_service_backend.games.domain.GameId;
import jakarta.persistence.*;
import lombok.Getter;
import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "games")
public class JpaGameEntity {
    @Id
    @Getter
    private UUID gameId;
    @Column(nullable = false)
    private String name;
    @Column(nullable = false)
    private String description;
    @Column()
    private String image;
    @Column(nullable = false)
    private String url;

    protected JpaGameEntity() {
    } // for JPA

    public JpaGameEntity(GameId gameId, String name, String description, String image, String url) {
        this.gameId = gameId.uuid();
        this.name = name;
        this.description = description;
        this.image = image;
        this.url = url;
    }

    public static JpaGameEntity fromDomain(Game game) {
        return new JpaGameEntity(game.gameId, game.name, game.description, game.image, game.url);
    }

    public Game toDomain() {
        return new Game(new GameId(gameId), name, description, image, url);
    }
}
