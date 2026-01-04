package be.kdg.ip.platform_service_backend.game.domain.game;

import be.kdg.ip.platform_service_backend.shared.domain.GameId;
import be.kdg.ip.platform_service_backend.shared.domain.Money;
import lombok.Getter;
import org.jmolecules.ddd.annotation.Entity;
import org.jmolecules.ddd.annotation.Identity;
import org.springframework.util.Assert;

@Getter
@Entity
public class Game {

    @Identity
    private final GameId id;
    private final String name;
    private final String description;
    private final String category;
    private final int minPlayers;
    private final int maxPlayers;
    private final String imageUrl;
    private final String url;
    private final boolean isActive;
    private final Money price;

    public Game(
            GameId id, String name, String description, String category,
            int minPlayers, int maxPlayers, String imageUrl, String url, boolean isActive, Money price
    ) {
        Assert.notNull(id, "GameId cannot be null");
        Assert.hasText(name, "Name cannot be empty");
        Assert.hasText(description, "Description cannot be empty");
        Assert.hasText(category, "Category cannot be empty");
        Assert.isTrue(minPlayers > 0, "Minimum players must be greater than 0");
        Assert.isTrue(maxPlayers >= minPlayers, "Max players must be greater than or equal to minimum players");
        Assert.hasText(imageUrl, "Image URL cannot be empty");
        Assert.hasText(url, "URL cannot be empty");
        Assert.notNull(isActive, "isActive cannot be null");
        Assert.notNull(price, "Price cannot be null");

        this.id = id;
        this.name = name;
        this.description = description;
        this.category = category;
        this.minPlayers = minPlayers;
        this.maxPlayers = maxPlayers;
        this.imageUrl = imageUrl;
        this.url = url;
        this.isActive = isActive;
        this.price = price;
    }

    public static Game create(
            String name,
            String description,
            String category,
            int minPlayers,
            int maxPlayers,
            String imageUrl,
            String url,
            Money price
    ) {
        return new Game(
                GameId.create(),
                name,
                description,
                category,
                minPlayers,
                maxPlayers,
                imageUrl,
                url,
                true,
                price
        );
    }
}
