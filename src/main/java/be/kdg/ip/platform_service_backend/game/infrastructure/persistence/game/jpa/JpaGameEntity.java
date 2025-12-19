package be.kdg.ip.platform_service_backend.game.infrastructure.persistence.game.jpa;

import be.kdg.ip.platform_service_backend.game.domain.game.Game;
import be.kdg.ip.platform_service_backend.game.domain.game.GameId;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Entity
@Table(name = "games")
@NoArgsConstructor
public class JpaGameEntity {

    @Id
    private UUID id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String description;

    @Column(nullable = false)
    private String category;

    @Column(nullable = false)
    private int minPlayers;

    @Column(nullable = false)
    private int maxPlayers;

    @Column(nullable = false)
    private String imageUrl;

    @Column(nullable = false)
    private String url;

    @Column(nullable = false)
    private boolean isActive;

    public JpaGameEntity(UUID id, String name, String description, String category, int minPlayers, int maxPlayers, String imageUrl, String url, boolean isActive) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.category = category;
        this.minPlayers = minPlayers;
        this.maxPlayers = maxPlayers;
        this.imageUrl = imageUrl;
        this.url = url;
        this.isActive = isActive;
    }

    public static JpaGameEntity fromDomain(Game game) {
        return new JpaGameEntity(
                game.getId().id(),
                game.getName(),
                game.getDescription(),
                game.getCategory(),
                game.getMinPlayers(),
                game.getMaxPlayers(),
                game.getImageUrl(),
                game.getUrl(),
                game.isActive());
    }

    public Game toDomain() {
        return new Game(
                new GameId(id),
                name,
                description,
                category,
                minPlayers,
                maxPlayers,
                imageUrl,
                url,
                isActive
        );
    }
}
