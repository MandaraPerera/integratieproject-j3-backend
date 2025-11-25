package be.kdg.ip.platform_service_backend.game.infrastructure.jpa;

import be.kdg.ip.platform_service_backend.game.domain.Game;
import be.kdg.ip.platform_service_backend.game.domain.GameId;
import jakarta.persistence.*;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Entity
@Table(name = "games")
@NoArgsConstructor
public class JpaGameEntity {

    @Id
    private UUID gameId;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String description;

    @Column
    private String image;

    @Column(nullable = false)
    private String url;

    @Column(nullable = false)
    private boolean active;

    public JpaGameEntity(GameId gameId, String name, String description, String image, String url, boolean active) {
        this.gameId = gameId.uuid();
        this.name = name;
        this.description = description;
        this.image = image;
        this.url = url;
        this.active = active;
    }

    public static JpaGameEntity fromDomain(Game game) {
        return new JpaGameEntity(game.getGameId(), game.getName(), game.getDescription(), game.getImage(), game.getUrl(), game.isActive());
    }

    public Game toDomain() {
        return new Game(new GameId(gameId), name, description, image, url, active);
    }
}
