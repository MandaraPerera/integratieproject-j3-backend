package be.kdg.ip.platform_service_backend.game.domain.library;

import be.kdg.ip.platform_service_backend.game.domain.game.GameId;
import be.kdg.ip.platform_service_backend.shared.domain.LibraryId;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import be.kdg.ip.platform_service_backend.user.domain.library.Library;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;

class LibraryTest {

    @Test
    void constructor_setsFields_andInitializesEmptySets() {
        // Arrange
        LibraryId libraryId = mock(LibraryId.class);
        PlayerId playerId = mock(PlayerId.class);

        // Act
        Library library = new Library(libraryId, playerId);

        // Assert
        assertThat(library.getId()).isSameAs(libraryId);
        assertThat(library.getPlayerId()).isSameAs(playerId);
        assertThat(library.getPurchasedGames()).isNotNull().isEmpty();
        assertThat(library.getFavouriteGames()).isNotNull().isEmpty();
    }

    @Test
    void constructor_throws_whenLibraryIdNull() {
        PlayerId playerId = mock(PlayerId.class);

        assertThatThrownBy(() -> new Library(null, playerId))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("LibraryId cannot be null");
    }

    @Test
    void constructor_throws_whenPlayerIdNull() {
        LibraryId libraryId = mock(LibraryId.class);

        assertThatThrownBy(() -> new Library(libraryId, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("PlayerId cannot be null");
    }

    @Test
    void purchasedGames_andFavouriteGames_areMutableSets_andIndependent() {
        // Arrange
        Library library = new Library(mock(LibraryId.class), mock(PlayerId.class));
        GameId game1 = mock(GameId.class);
        GameId game2 = mock(GameId.class);

        // Act
        library.getPurchasedGames().add(game1);
        library.getPurchasedGames().add(game1); // duplicate
        library.getFavouriteGames().add(game2);

        // Assert
        assertThat(library.getPurchasedGames()).containsExactly(game1);
        assertThat(library.getFavouriteGames()).containsExactly(game2);
        assertThat(library.getPurchasedGames()).doesNotContain(game2);
        assertThat(library.getFavouriteGames()).doesNotContain(game1);
    }
}
