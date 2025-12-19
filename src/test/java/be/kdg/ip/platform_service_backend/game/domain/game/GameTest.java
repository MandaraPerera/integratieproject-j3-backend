package be.kdg.ip.platform_service_backend.game.domain.game;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class GameTest {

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

        // Act
        Game game = Game.create(name, description, category, minPlayers, maxPlayers, imageUrl, url);

        // Assert
        assertThat(game.getId()).isNotNull();
        assertThat(game.getName()).isEqualTo(name);
        assertThat(game.getDescription()).isEqualTo(description);
        assertThat(game.getMinPlayers()).isEqualTo(minPlayers);
        assertThat(game.getMaxPlayers()).isEqualTo(maxPlayers);
        assertThat(game.getImageUrl()).isEqualTo(imageUrl);
        assertThat(game.getUrl()).isEqualTo(url);
        assertThat(game.isActive()).isTrue();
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
                true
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
                true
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
                true
        )).isInstanceOf(IllegalArgumentException.class)
          .hasMessageContaining("Description cannot be empty");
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
                true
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
                true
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
                true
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
                true
        )).isInstanceOf(IllegalArgumentException.class);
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
                "http://url"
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
                "http://url"
        )).isInstanceOf(IllegalArgumentException.class);
    }
}
