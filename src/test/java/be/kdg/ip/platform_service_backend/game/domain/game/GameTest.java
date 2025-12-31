package be.kdg.ip.platform_service_backend.game.domain.game;

import be.kdg.ip.platform_service_backend.shared.domain.GameId;
import be.kdg.ip.platform_service_backend.shared.domain.Money;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Currency;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GameTest {

    private static final Money VALID_PRICE = new Money(BigDecimal.valueOf(19.99), Currency.getInstance("EUR"));

    @Test
    void create_createsActiveGame_withGeneratedId_andCopiesFields() {
        // Arrange
        String name = "Tic Tac Toe";
        String description = "3x3 game";
        String category = "strategy";
        int minPlayers = 2;
        int maxPlayers = 2;
        String imageUrl = "http://image";
        String url = "http://game";
        Money price = VALID_PRICE;

        // Act
        Game game = Game.create(name, description, category, minPlayers, maxPlayers, imageUrl, url, price);

        // Assert
        assertThat(game.getId()).isNotNull();
        assertThat(game.getName()).isEqualTo(name);
        assertThat(game.getDescription()).isEqualTo(description);
        assertThat(game.getCategory()).isEqualTo(category);
        assertThat(game.getMinPlayers()).isEqualTo(minPlayers);
        assertThat(game.getMaxPlayers()).isEqualTo(maxPlayers);
        assertThat(game.getImageUrl()).isEqualTo(imageUrl);
        assertThat(game.getUrl()).isEqualTo(url);
        assertThat(game.isActive()).isTrue();
        assertThat(game.getPrice()).isEqualTo(price);
    }

    @Test
    void constructor_throws_whenIdNull() {
        assertThatThrownBy(() -> new Game(
                null,
                "Name",
                "Desc",
                "strategy",
                1,
                1,
                "http://image",
                "http://url",
                true,
                VALID_PRICE
        )).isInstanceOf(IllegalArgumentException.class)
          .hasMessageContaining("GameId cannot be null");
    }

    @Test
    void constructor_throws_whenNameBlank() {
        assertThatThrownBy(() -> new Game(
                GameId.create(),
                "   ",
                "Desc",
                "strategy",
                1,
                1,
                "http://image",
                "http://url",
                true,
                VALID_PRICE
        )).isInstanceOf(IllegalArgumentException.class)
          .hasMessageContaining("Name cannot be empty");
    }

    @Test
    void constructor_throws_whenDescriptionBlank() {
        assertThatThrownBy(() -> new Game(
                GameId.create(),
                "Name",
                "",
                "strategy",
                1,
                1,
                "http://image",
                "http://url",
                true,
                VALID_PRICE
        )).isInstanceOf(IllegalArgumentException.class)
          .hasMessageContaining("Description cannot be empty");
    }

    @Test
    void constructor_throws_whenCategoryBlank() {
        assertThatThrownBy(() -> new Game(
                GameId.create(),
                "Name",
                "Desc",
                "   ",
                1,
                1,
                "http://image",
                "http://url",
                true,
                VALID_PRICE
        )).isInstanceOf(IllegalArgumentException.class)
          .hasMessageContaining("Category cannot be empty");
    }

    @Test
    void constructor_throws_whenMinPlayersNotGreaterThanZero() {
        assertThatThrownBy(() -> new Game(
                GameId.create(),
                "Name",
                "Desc",
                "strategy",
                0,
                1,
                "http://image",
                "http://url",
                true,
                VALID_PRICE
        )).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void constructor_throws_whenMaxPlayersLessThanMinPlayers() {
        assertThatThrownBy(() -> new Game(
                GameId.create(),
                "Name",
                "Desc",
                "strategy",
                3,
                2,
                "http://image",
                "http://url",
                true,
                VALID_PRICE
        )).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void constructor_throws_whenImageUrlBlank() {
        assertThatThrownBy(() -> new Game(
                GameId.create(),
                "Name",
                "Desc",
                "strategy",
                1,
                1,
                " ",
                "http://url",
                true,
                VALID_PRICE
        )).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void constructor_throws_whenUrlBlank() {
        assertThatThrownBy(() -> new Game(
                GameId.create(),
                "Name",
                "Desc",
                "strategy",
                1,
                1,
                "http://image",
                "",
                true,
                VALID_PRICE
        )).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void constructor_throws_whenPriceNull() {
        assertThatThrownBy(() -> new Game(
                GameId.create(),
                "Name",
                "Desc",
                "strategy",
                1,
                1,
                "http://image",
                "http://url",
                true,
                null
        )).isInstanceOf(IllegalArgumentException.class)
          .hasMessageContaining("Price cannot be null");
    }

    @Test
    void create_throws_whenNameInvalid() {
        assertThatThrownBy(() -> Game.create(
                "",
                "Desc",
                "strategy",
                1,
                1,
                "http://image",
                "http://url",
                VALID_PRICE
        )).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void create_throws_whenMaxPlayersLessThanMinPlayers() {
        assertThatThrownBy(() -> Game.create(
                "Name",
                "Desc",
                "strategy",
                2,
                1,
                "http://image",
                "http://url",
                VALID_PRICE
        )).isInstanceOf(IllegalArgumentException.class);
    }
}
