package be.kdg.ip.platform_service_backend.game.domain.session;

import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;

class GameSessionTest {

    @Test
    void create_generatesId_setsStartedAt_setsGameUrl_andCopiesPlayers() {
        // Arrange
        PlayerId p1 = PlayerId.create();
        PlayerId p2 = PlayerId.create();
        List<GameSessionPlayer> players = List.of(
                new GameSessionPlayer(p1, "u1"),
                new GameSessionPlayer(p2, "u2")
        );
        String baseUrl = "http://game/";

        // Act
        GameSession session = GameSession.create(players, baseUrl);

        // Assert
        assertThat(session.getId()).isNotNull();
        assertThat(session.getStartedAt()).isNotNull();
        assertThat(session.getEndedAt()).isNull();
        assertThat(session.getWinner()).isNull();
        assertThat(session.getPlayers()).containsExactlyElementsOf(players);
        assertThat(session.getGameUrl()).startsWith(baseUrl);
        assertThat(session.getGameUrl()).contains(session.getId().id().toString());
    }

    @Test
    void constructor_throws_whenIdNull() {
        assertThatThrownBy(() -> new GameSession(
                null,
                Instant.now(),
                null,
                "http://game/123",
                null,
                List.of(new GameSessionPlayer(PlayerId.create(), "u"))
        )).isInstanceOf(IllegalArgumentException.class)
          .hasMessageContaining("GameSessionId cannot be null");
    }

    @Test
    void constructor_throws_whenStartedAtNull() {
        assertThatThrownBy(() -> new GameSession(
                GameSessionId.create(),
                null,
                null,
                "http://game/123",
                null,
                List.of(new GameSessionPlayer(PlayerId.create(), "u"))
        )).isInstanceOf(IllegalArgumentException.class)
          .hasMessageContaining("StartedAt cannot be null");
    }

    @Test
    void constructor_throws_whenGameUrlNull() {
        assertThatThrownBy(() -> new GameSession(
                GameSessionId.create(),
                Instant.now(),
                null,
                null,
                null,
                List.of(new GameSessionPlayer(PlayerId.create(), "u"))
        )).isInstanceOf(IllegalArgumentException.class)
          .hasMessageContaining("GameUrl cannot be null");
    }

    @Test
    void constructor_throws_whenPlayersEmpty() {
        assertThatThrownBy(() -> new GameSession(
                GameSessionId.create(),
                Instant.now(),
                null,
                "http://game/123",
                null,
                List.of()
        )).isInstanceOf(IllegalArgumentException.class)
          .hasMessageContaining("Players cannot be empty");
    }

    @Test
    void end_setsEndedAt_andSetsWinner_whenWinnerProvided() {
        // Arrange
        PlayerId p1 = PlayerId.create();
        GameSession session = GameSession.create(
                List.of(new GameSessionPlayer(p1, "u1")),
                "http://game/"
        );
        String winner = PlayerId.create().toString();

        // Act
        session.end(winner);

        // Assert
        assertThat(session.isEnded()).isTrue();
        assertThat(session.getEndedAt()).isNotNull();
        assertThat(session.getWinner()).isEqualTo(winner);
    }

    @Test
    void end_setsEndedAt_andKeepsWinnerNull_whenDraw() {
        // Arrange
        PlayerId p1 = PlayerId.create();
        GameSession session = GameSession.create(
                List.of(new GameSessionPlayer(p1, "u1")),
                "http://game/"
        );

        // Act
        session.end(null);

        // Assert
        assertThat(session.isEnded()).isTrue();
        assertThat(session.getEndedAt()).isNotNull();
        assertThat(session.getWinner()).isNull();
    }

    @Test
    void hasPlayer_returnsTrue_whenPresent_andFalse_whenAbsent() {
        // Arrange
        PlayerId p1 = PlayerId.create();
        PlayerId p2 = PlayerId.create();
        PlayerId outsider = PlayerId.create();

        GameSession session = GameSession.create(
                List.of(
                        new GameSessionPlayer(p1, "u1"),
                        new GameSessionPlayer(p2, "u2")
                ),
                "http://game/"
        );

        // Act + Assert
        assertThat(session.hasPlayer(p1)).isTrue();
        assertThat(session.hasPlayer(p2)).isTrue();
        assertThat(session.hasPlayer(outsider)).isFalse();
    }

    @Test
    void constructor_allowsNullEndedAt_andNullWinner() {
        // Arrange
        GameSessionId id = mock(GameSessionId.class);
        Instant startedAt = Instant.now();
        List<GameSessionPlayer> players = List.of(new GameSessionPlayer(PlayerId.create(), "u"));

        // Act
        GameSession session = new GameSession(id, startedAt, null, "http://game/1", null, players);

        // Assert
        assertThat(session.getEndedAt()).isNull();
        assertThat(session.getWinner()).isNull();
        assertThat(session.isEnded()).isFalse();
    }
}
