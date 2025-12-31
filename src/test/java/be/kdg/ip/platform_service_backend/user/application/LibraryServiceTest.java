package be.kdg.ip.platform_service_backend.user.application;

import be.kdg.ip.platform_service_backend.shared.domain.GameId;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import be.kdg.ip.platform_service_backend.user.domain.library.Library;
import be.kdg.ip.platform_service_backend.user.domain.library.LibraryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class LibraryServiceTest {

    private LibraryRepository repository;
    private LibraryService libraryService;

    @BeforeEach
    void setUp() {
        repository = mock(LibraryRepository.class);
        libraryService = new LibraryService(repository);
    }

    @Test
    void createForPlayer_createsAndSavesLibrary() {
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        Library saved = mock(Library.class);

        when(repository.save(any(Library.class))).thenReturn(saved);

        Library result = libraryService.createForPlayer(playerId);

        assertThat(result).isSameAs(saved);
        verify(repository).save(any(Library.class));
        verifyNoMoreInteractions(repository);
    }

    @Test
    void getForPlayer_returnsExisting_whenFound() {
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        Library existing = mock(Library.class);

        when(repository.findByPlayerId(playerId)).thenReturn(Optional.of(existing));

        Library found = libraryService.getForPlayer(playerId);

        assertThat(found).isSameAs(existing);
        verify(repository).findByPlayerId(playerId);
        verifyNoMoreInteractions(repository);
    }

    @Test
    void getForPlayer_throws_whenMissing() {
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        when(repository.findByPlayerId(playerId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> libraryService.getForPlayer(playerId))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Library not found for player");

        verify(repository).findByPlayerId(playerId);
        verifyNoMoreInteractions(repository);
    }

    @Test
    void addFavouriteForCurrentPlayer_delegatesToLibrary_andSaves_whenAdded() {
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        GameId gameId = new GameId(UUID.randomUUID());

        Library lib = mock(Library.class);
        when(repository.findByPlayerId(playerId)).thenReturn(Optional.of(lib));
        when(lib.addFavourite(gameId)).thenReturn(true);

        boolean result = libraryService.addFavouriteForCurrentPlayer(gameId, playerId);

        assertThat(result).isTrue();

        InOrder inOrder = inOrder(repository, lib);
        inOrder.verify(repository).findByPlayerId(playerId);
        inOrder.verify(lib).addFavourite(gameId);
        inOrder.verify(repository).save(lib);

        verifyNoMoreInteractions(repository, lib);
    }

    @Test
    void addFavouriteForCurrentPlayer_returnsFalse_whenAlreadyFavourite_butStillSaves() {
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        GameId gameId = new GameId(UUID.randomUUID());

        Library lib = mock(Library.class);
        when(repository.findByPlayerId(playerId)).thenReturn(Optional.of(lib));
        when(lib.addFavourite(gameId)).thenReturn(false);

        boolean result = libraryService.addFavouriteForCurrentPlayer(gameId, playerId);

        assertThat(result).isFalse();

        verify(repository).findByPlayerId(playerId);
        verify(lib).addFavourite(gameId);
        verify(repository).save(lib);
        verifyNoMoreInteractions(repository, lib);
    }

    @Test
    void deleteFavouriteForCurrentPlayer_returnsFalse_whenNoLibrary() {
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        when(repository.findByPlayerId(playerId)).thenReturn(Optional.empty());

        boolean removed = libraryService.deleteFavouriteForCurrentPlayer(new GameId(UUID.randomUUID()), playerId);

        assertThat(removed).isFalse();
        verify(repository).findByPlayerId(playerId);
        verifyNoMoreInteractions(repository);
    }

    @Test
    void deleteFavouriteForCurrentPlayer_returnsFalse_whenRemoveReturnsFalse_butStillSaves() {
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        GameId gameId = new GameId(UUID.randomUUID());
        Library lib = mock(Library.class);

        when(repository.findByPlayerId(playerId)).thenReturn(Optional.of(lib));
        when(lib.removeFavourite(gameId)).thenReturn(false);

        boolean removed = libraryService.deleteFavouriteForCurrentPlayer(gameId, playerId);

        assertThat(removed).isFalse();
        verify(repository).findByPlayerId(playerId);
        verify(lib).removeFavourite(gameId);
        verify(repository).save(lib);
        verifyNoMoreInteractions(repository, lib);
    }

    @Test
    void deleteFavouriteForCurrentPlayer_returnsTrue_whenRemoved_andStillSaves() {
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        GameId gameId = new GameId(UUID.randomUUID());
        Library lib = mock(Library.class);

        when(repository.findByPlayerId(playerId)).thenReturn(Optional.of(lib));
        when(lib.removeFavourite(gameId)).thenReturn(true);

        boolean removed = libraryService.deleteFavouriteForCurrentPlayer(gameId, playerId);

        assertThat(removed).isTrue();
        verify(repository).findByPlayerId(playerId);
        verify(lib).removeFavourite(gameId);
        verify(repository).save(lib);
        verifyNoMoreInteractions(repository, lib);
    }

    @Test
    void isFavouriteForCurrentPlayer_returnsLibraryFlag() {
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        GameId gameId = new GameId(UUID.randomUUID());
        Library lib = mock(Library.class);

        when(repository.findByPlayerId(playerId)).thenReturn(Optional.of(lib));
        when(lib.isFavourite(gameId)).thenReturn(true);

        boolean fav = libraryService.isFavouriteForCurrentPlayer(gameId, playerId);

        assertThat(fav).isTrue();
        verify(repository).findByPlayerId(playerId);
        verify(lib).isFavourite(gameId);
        verifyNoMoreInteractions(repository, lib);
    }

    @Test
    void isPurchasedForCurrentPlayer_returnsLibraryFlag() {
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        GameId gameId = new GameId(UUID.randomUUID());
        Library lib = mock(Library.class);

        when(repository.findByPlayerId(playerId)).thenReturn(Optional.of(lib));
        when(lib.isPurchased(gameId)).thenReturn(true);

        boolean purchased = libraryService.isPurchasedForCurrentPlayer(gameId, playerId);

        assertThat(purchased).isTrue();
        verify(repository).findByPlayerId(playerId);
        verify(lib).isPurchased(gameId);
        verifyNoMoreInteractions(repository, lib);
    }

    @Test
    void getFavouriteGamesForPlayer_returnsEmptySet_whenNoLibrary() {
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        when(repository.findByPlayerId(playerId)).thenReturn(Optional.empty());

        Set<GameId> result = libraryService.getFavouriteGamesForPlayer(playerId);

        assertThat(result).isNotNull().isEmpty();
        verify(repository).findByPlayerId(playerId);
        verifyNoMoreInteractions(repository);
    }

    @Test
    void getFavouriteGamesForPlayer_returnsSetFromLibrary_whenExists() {
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        Library lib = mock(Library.class);

        Set<GameId> favs = Set.of(new GameId(UUID.randomUUID()), new GameId(UUID.randomUUID()));

        when(repository.findByPlayerId(playerId)).thenReturn(Optional.of(lib));
        when(lib.getFavouriteGames()).thenReturn(favs);

        Set<GameId> result = libraryService.getFavouriteGamesForPlayer(playerId);

        assertThat(result).isSameAs(favs);

        verify(repository).findByPlayerId(playerId);
        verify(lib).getFavouriteGames();
        verifyNoMoreInteractions(repository, lib);
    }
}
