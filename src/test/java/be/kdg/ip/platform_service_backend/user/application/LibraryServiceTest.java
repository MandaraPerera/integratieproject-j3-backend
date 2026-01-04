package be.kdg.ip.platform_service_backend.user.application;

import be.kdg.ip.platform_service_backend.shared.domain.GameId;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import be.kdg.ip.platform_service_backend.user.domain.library.Library;
import be.kdg.ip.platform_service_backend.user.domain.library.LibraryRepository;
import be.kdg.ip.platform_service_backend.user.domain.library.exception.GameAlreadyInFavouritesException;
import be.kdg.ip.platform_service_backend.user.domain.library.exception.GameNotInFavouritesException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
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
        // Arrange
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        Library saved = mock(Library.class);
        when(repository.save(any(Library.class))).thenReturn(saved);

        // Act
        Library result = libraryService.createForPlayer(playerId);

        // Assert
        assertThat(result).isSameAs(saved);
        verify(repository).save(any(Library.class));
        verifyNoMoreInteractions(repository);
    }

    @Test
    void getForPlayer_returnsExisting_whenFound() {
        // Arrange
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        Library existing = mock(Library.class);
        when(repository.findByPlayerId(playerId)).thenReturn(Optional.of(existing));

        // Act
        Library found = libraryService.getForPlayer(playerId);

        // Assert
        assertThat(found).isSameAs(existing);
        verify(repository).findByPlayerId(playerId);
        verifyNoMoreInteractions(repository);
    }

    @Test
    void getForPlayer_throws_whenMissing() {
        // Arrange
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        when(repository.findByPlayerId(playerId)).thenReturn(Optional.empty());

        // Act + Assert
        assertThatThrownBy(() -> libraryService.getForPlayer(playerId))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Library not found for player");

        verify(repository).findByPlayerId(playerId);
        verifyNoMoreInteractions(repository);
    }

    @Test
    void addFavouriteForCurrentPlayer_addsAndSaves_whenNotYetFavourite() {
        // Arrange
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        GameId gameId = new GameId(UUID.randomUUID());
        Library lib = mock(Library.class);

        when(repository.findByPlayerId(playerId)).thenReturn(Optional.of(lib));
        when(lib.isFavourite(gameId)).thenReturn(false);
        when(lib.addFavourite(gameId)).thenReturn(true);

        // Act
        boolean added = libraryService.addFavouriteForCurrentPlayer(gameId, playerId);

        // Assert
        assertThat(added).isTrue();

        InOrder inOrder = inOrder(repository, lib);
        inOrder.verify(repository).findByPlayerId(playerId);
        inOrder.verify(lib).isFavourite(gameId);
        inOrder.verify(lib).addFavourite(gameId);
        inOrder.verify(repository).save(lib);

        verifyNoMoreInteractions(repository, lib);
    }

    @Test
    void addFavouriteForCurrentPlayer_throws_whenAlreadyFavourite_andDoesNotSave() {
        // Arrange
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        GameId gameId = new GameId(UUID.randomUUID());
        Library lib = mock(Library.class);

        when(repository.findByPlayerId(playerId)).thenReturn(Optional.of(lib));
        when(lib.isFavourite(gameId)).thenReturn(true);

        // Act + Assert
        assertThatThrownBy(() -> libraryService.addFavouriteForCurrentPlayer(gameId, playerId))
                .isInstanceOf(GameAlreadyInFavouritesException.class);

        verify(repository).findByPlayerId(playerId);
        verify(lib).isFavourite(gameId);
        verify(repository, never()).save(any(Library.class));
        verify(lib, never()).addFavourite(any(GameId.class));
        verifyNoMoreInteractions(repository, lib);
    }

    @Test
    void deleteFavouriteForCurrentPlayer_removesAndSaves_whenFavouriteExists() {
        // Arrange
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        GameId gameId = new GameId(UUID.randomUUID());
        Library lib = mock(Library.class);

        when(repository.findByPlayerId(playerId)).thenReturn(Optional.of(lib));
        when(lib.isFavourite(gameId)).thenReturn(true);
        when(lib.removeFavourite(gameId)).thenReturn(true);

        // Act
        boolean removed = libraryService.deleteFavouriteForCurrentPlayer(gameId, playerId);

        // Assert
        assertThat(removed).isTrue();

        InOrder inOrder = inOrder(repository, lib);
        inOrder.verify(repository).findByPlayerId(playerId);
        inOrder.verify(lib).isFavourite(gameId);
        inOrder.verify(lib).removeFavourite(gameId);
        inOrder.verify(repository).save(lib);

        verifyNoMoreInteractions(repository, lib);
    }

    @Test
    void deleteFavouriteForCurrentPlayer_throws_whenNotFavourite_andDoesNotSave() {
        // Arrange
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        GameId gameId = new GameId(UUID.randomUUID());
        Library lib = mock(Library.class);

        when(repository.findByPlayerId(playerId)).thenReturn(Optional.of(lib));
        when(lib.isFavourite(gameId)).thenReturn(false);

        // Act + Assert
        assertThatThrownBy(() -> libraryService.deleteFavouriteForCurrentPlayer(gameId, playerId))
                .isInstanceOf(GameNotInFavouritesException.class);

        verify(repository).findByPlayerId(playerId);
        verify(lib).isFavourite(gameId);
        verify(repository, never()).save(any(Library.class));
        verify(lib, never()).removeFavourite(any(GameId.class));
        verifyNoMoreInteractions(repository, lib);
    }

    @Test
    void isFavouriteForCurrentPlayer_delegatesToLibrary() {
        // Arrange
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        GameId gameId = new GameId(UUID.randomUUID());
        Library lib = mock(Library.class);

        when(repository.findByPlayerId(playerId)).thenReturn(Optional.of(lib));
        when(lib.isFavourite(gameId)).thenReturn(true);

        // Act
        boolean fav = libraryService.isFavouriteForCurrentPlayer(gameId, playerId);

        // Assert
        assertThat(fav).isTrue();
        verify(repository).findByPlayerId(playerId);
        verify(lib).isFavourite(gameId);
        verifyNoMoreInteractions(repository, lib);
    }

    @Test
    void isPurchasedForCurrentPlayer_delegatesToLibrary() {
        // Arrange
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        GameId gameId = new GameId(UUID.randomUUID());
        Library lib = mock(Library.class);

        when(repository.findByPlayerId(playerId)).thenReturn(Optional.of(lib));
        when(lib.isPurchased(gameId)).thenReturn(true);

        // Act
        boolean purchased = libraryService.isPurchasedForCurrentPlayer(gameId, playerId);

        // Assert
        assertThat(purchased).isTrue();
        verify(repository).findByPlayerId(playerId);
        verify(lib).isPurchased(gameId);
        verifyNoMoreInteractions(repository, lib);
    }

    @Test
    void getFavouriteGamesForPlayer_returnsEmptySet_whenNoLibrary() {
        // Arrange
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        when(repository.findByPlayerId(playerId)).thenReturn(Optional.empty());

        // Act
        Set<GameId> result = libraryService.getFavouriteGamesForPlayer(playerId);

        // Assert
        assertThat(result).isNotNull().isEmpty();
        verify(repository).findByPlayerId(playerId);
        verifyNoMoreInteractions(repository);
    }

    @Test
    void getFavouriteGamesForPlayer_returnsSetFromLibrary_whenExists() {
        // Arrange
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        Library lib = mock(Library.class);
        Set<GameId> favs = Set.of(new GameId(UUID.randomUUID()), new GameId(UUID.randomUUID()));

        when(repository.findByPlayerId(playerId)).thenReturn(Optional.of(lib));
        when(lib.getFavouriteGames()).thenReturn(favs);

        // Act
        Set<GameId> result = libraryService.getFavouriteGamesForPlayer(playerId);

        // Assert
        assertThat(result).isSameAs(favs);
        verify(repository).findByPlayerId(playerId);
        verify(lib).getFavouriteGames();
        verifyNoMoreInteractions(repository, lib);
    }

    @Test
    void getPurchasedGamesForPlayer_returnsEmptySet_whenNoLibrary() {
        // Arrange
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        when(repository.findByPlayerId(playerId)).thenReturn(Optional.empty());

        // Act
        Set<GameId> result = libraryService.getPurchasedGamesForPlayer(playerId);

        // Assert
        assertThat(result).isNotNull().isEmpty();
        verify(repository).findByPlayerId(playerId);
        verifyNoMoreInteractions(repository);
    }

    @Test
    void getPurchasedGamesForPlayer_returnsSetFromLibrary_whenExists() {
        // Arrange
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        Library lib = mock(Library.class);
        Set<GameId> purchased = Set.of(new GameId(UUID.randomUUID()), new GameId(UUID.randomUUID()));

        when(repository.findByPlayerId(playerId)).thenReturn(Optional.of(lib));
        when(lib.getPurchasedGames()).thenReturn(purchased);

        // Act
        Set<GameId> result = libraryService.getPurchasedGamesForPlayer(playerId);

        // Assert
        assertThat(result).isSameAs(purchased);
        verify(repository).findByPlayerId(playerId);
        verify(lib).getPurchasedGames();
        verifyNoMoreInteractions(repository, lib);
    }
}
