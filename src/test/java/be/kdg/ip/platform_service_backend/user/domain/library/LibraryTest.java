package be.kdg.ip.platform_service_backend.user.domain.library;

import be.kdg.ip.platform_service_backend.game.domain.game.GameId;
import be.kdg.ip.platform_service_backend.shared.domain.LibraryId;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;

class LibraryTest {

    @Test
    void constructor_setsFields_andInitializesEmptySets() {
        LibraryId libraryId = mock(LibraryId.class);
        PlayerId playerId = mock(PlayerId.class);

        Library library = new Library(libraryId, playerId);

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
        Library library = new Library(mock(LibraryId.class), mock(PlayerId.class));
        GameId game1 = mock(GameId.class);
        GameId game2 = mock(GameId.class);

        library.getPurchasedGames().add(game1);
        library.getPurchasedGames().add(game1); // duplicate should be ignored
        library.getFavouriteGames().add(game2);

        assertThat(library.getPurchasedGames()).containsExactly(game1);
        assertThat(library.getFavouriteGames()).containsExactly(game2);
        assertThat(library.getPurchasedGames()).doesNotContain(game2);
        assertThat(library.getFavouriteGames()).doesNotContain(game1);
    }

    @Test
    void addPurchasedGame_addsGame() {
        Library library = new Library(mock(LibraryId.class), mock(PlayerId.class));
        GameId game = mock(GameId.class);

        library.addPurchasedGame(game);

        assertThat(library.getPurchasedGames()).containsExactly(game);
    }

    @Test
    void addFavourite_returnsTrue_whenNew_andFalse_whenDuplicate() {
        Library library = new Library(mock(LibraryId.class), mock(PlayerId.class));
        GameId game = mock(GameId.class);

        boolean first = library.addFavourite(game);
        boolean second = library.addFavourite(game);

        assertThat(first).isTrue();
        assertThat(second).isFalse();
        assertThat(library.getFavouriteGames()).containsExactly(game);
    }

    @Test
    void removeFavourite_returnsTrue_whenPresent_andFalse_whenAbsent() {
        Library library = new Library(mock(LibraryId.class), mock(PlayerId.class));
        GameId game = mock(GameId.class);

        library.addFavourite(game);
        boolean removedFirst = library.removeFavourite(game);
        boolean removedSecond = library.removeFavourite(game);

        assertThat(removedFirst).isTrue();
        assertThat(removedSecond).isFalse();
        assertThat(library.getFavouriteGames()).isEmpty();
    }

    @Test
    void toggleFavourite_flipsState_and_returnsCurrentState() {
        Library library = new Library(mock(LibraryId.class), mock(PlayerId.class));
        GameId game = mock(GameId.class);

        boolean afterAdd = library.toggleFavourite(game); // should add -> true
        boolean afterRemove = library.toggleFavourite(game); // should remove -> false

        assertThat(afterAdd).isTrue();
        assertThat(afterRemove).isFalse();
        assertThat(library.isFavourite(game)).isFalse();
    }

    @Test
    void isFavourite_reflectsMembership() {
        Library library = new Library(mock(LibraryId.class), mock(PlayerId.class));
        GameId game = mock(GameId.class);

        assertThat(library.isFavourite(game)).isFalse();
        library.addFavourite(game);
        assertThat(library.isFavourite(game)).isTrue();
    }
}