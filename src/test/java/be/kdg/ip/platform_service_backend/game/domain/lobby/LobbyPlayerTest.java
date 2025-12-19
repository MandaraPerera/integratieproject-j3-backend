package be.kdg.ip.platform_service_backend.game.domain.lobby;

import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.mock;

class LobbyPlayerTest {

    @Test
    void create_setsGeneratedId_setsJoinedAt_andCopiesFields() {
        // Arrange
        PlayerId playerId = PlayerId.create();
        String username = "alice";

        // Act
        LobbyPlayer lp = LobbyPlayer.create(playerId, username, true);

        // Assert
        assertThat(lp.getId()).isNotNull();
        assertThat(lp.getPlayerId()).isEqualTo(playerId);
        assertThat(lp.getUsername()).isEqualTo(username);
        assertThat(lp.isHost()).isTrue();
        assertThat(lp.getJoinedAt()).isNotNull();
    }

    @Test
    void promoteToHost_setsHostTrue() {
        // Arrange
        LobbyPlayer lp = LobbyPlayer.create(PlayerId.create(), "bob", false);
        assertThat(lp.isHost()).isFalse();

        // Act
        lp.promoteToHost();

        // Assert
        assertThat(lp.isHost()).isTrue();
    }

    @Test
    void constructor_throws_whenIdNull() {
        assertThatThrownBy(() -> new LobbyPlayer(
                null,
                PlayerId.create(),
                "user",
                false,
                Instant.now()
        )).isInstanceOf(IllegalArgumentException.class)
          .hasMessageContaining("LobbyPlayerId cannot be null");
    }

    @Test
    void constructor_throws_whenPlayerIdNull() {
        LobbyPlayerId id = mock(LobbyPlayerId.class);

        assertThatThrownBy(() -> new LobbyPlayer(
                id,
                null,
                "user",
                false,
                Instant.now()
        )).isInstanceOf(IllegalArgumentException.class)
          .hasMessageContaining("PlayerId cannot be null");
    }

    @Test
    void constructor_throws_whenUsernameBlank() {
        LobbyPlayerId id = mock(LobbyPlayerId.class);

        assertThatThrownBy(() -> new LobbyPlayer(
                id,
                PlayerId.create(),
                "   ",
                false,
                Instant.now()
        )).isInstanceOf(IllegalArgumentException.class)
          .hasMessageContaining("Username cannot be empty");
    }

    @Test
    void constructor_allowsNullJoinedAt() {
        // Arrange
        LobbyPlayerId id = mock(LobbyPlayerId.class);
        PlayerId playerId = PlayerId.create();

        // Act
        LobbyPlayer lp = new LobbyPlayer(id, playerId, "user", false, null);

        // Assert
        assertThat(lp.getJoinedAt()).isNull();
    }
}
