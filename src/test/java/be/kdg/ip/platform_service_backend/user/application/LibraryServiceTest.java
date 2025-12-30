package be.kdg.ip.platform_service_backend.user.application;

import be.kdg.ip.platform_service_backend.shared.domain.GameId;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import be.kdg.ip.platform_service_backend.user.domain.library.Library;
import be.kdg.ip.platform_service_backend.user.domain.library.LibraryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class LibraryServiceTest {

    private LibraryRepository repository;
    private LibraryService libraryService;
    private UserContextImpl userContext;

    @BeforeEach
    void setUp() {
        repository = mock(LibraryRepository.class);
        libraryService = new LibraryService(repository);
    }

    @Test
    void getOrCreateLibraryForPlayer_returnsExisting_whenFound() {
        UUID playerUuid = UUID.randomUUID();
        PlayerId playerId = new PlayerId(playerUuid);
        Library existing = mock(Library.class);

        when(repository.findByPlayerId(playerId)).thenReturn(Optional.of(existing));

        Library found = libraryService.getOrCreateLibraryForPlayer(playerId);

        assertThat(found).isSameAs(existing);
        verify(repository).findByPlayerId(playerId);
        verifyNoMoreInteractions(repository);
    }

    @Test
    void getOrCreateLibraryForPlayer_createsAndSaves_whenMissing() {
        UUID playerUuid = UUID.randomUUID();
        PlayerId playerId = new PlayerId(playerUuid);

        when(repository.findByPlayerId(playerId)).thenReturn(Optional.empty());
        // return the saved instance as-is
        when(repository.save(any(Library.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Library created = libraryService.getOrCreateLibraryForPlayer(playerId);

        ArgumentCaptor<Library> captor = ArgumentCaptor.forClass(Library.class);
        verify(repository).findByPlayerId(playerId);
        verify(repository).save(captor.capture());

        assertThat(created).isSameAs(captor.getValue());
        assertThat(created).isNotNull();
    }

    @Test
    void addFavouriteForCurrentPlayer_delegatesToLibrary_andSaves_whenAdded() {
        UUID playerUuid = UUID.randomUUID();
        PlayerId playerId = new PlayerId(playerUuid);
        UUID gameUuid = UUID.randomUUID();
        GameId gameId = new GameId(gameUuid);

        Library lib = mock(Library.class);
        when(repository.findByPlayerId(playerId)).thenReturn(Optional.of(lib));
        when(lib.addFavourite(gameId)).thenReturn(true);

        boolean result = libraryService.addFavouriteForCurrentPlayer(gameId, playerId);

        assertThat(result).isTrue();
        verify(lib).addFavourite(gameId);
        verify(repository).save(lib);
        verify(repository).findByPlayerId(playerId);
        verifyNoMoreInteractions(repository, lib);
    }

    @Test
    void addFavouriteForCurrentPlayer_returnsFalse_whenAlreadyFavourite() {
        UUID playerUuid = UUID.randomUUID();
        PlayerId playerId = new PlayerId(playerUuid);
        UUID gameUuid = UUID.randomUUID();
        GameId gameId = new GameId(gameUuid);

        Library lib = mock(Library.class);
        when(repository.findByPlayerId(playerId)).thenReturn(Optional.of(lib));
        when(lib.addFavourite(gameId)).thenReturn(false);

        boolean result = libraryService.addFavouriteForCurrentPlayer(gameId, playerId);

        assertThat(result).isFalse();
        verify(lib).addFavourite(gameId);
        verify(repository).save(lib);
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
    void deleteFavouriteForCurrentPlayer_removesAndSaves_whenExists() {
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        GameId gameId = new GameId(UUID.randomUUID());
        Library lib = mock(Library.class);

        when(repository.findByPlayerId(playerId)).thenReturn(Optional.of(lib));
        when(lib.removeFavourite(gameId)).thenReturn(true);

        boolean removed = libraryService.deleteFavouriteForCurrentPlayer(gameId, playerId);

        assertThat(removed).isTrue();
        verify(lib).removeFavourite(gameId);
        verify(repository).save(lib);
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
        verify(lib).isFavourite(gameId);
    }

    @Test
    void addGameToPlayer_throwsWhenLibraryMissing() {
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        GameId gameId = new GameId(UUID.randomUUID());

        when(repository.findByPlayerId(playerId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userContext.addGameToPlayer(playerId, gameId))
                .isInstanceOf(IllegalArgumentException.class);

        verify(repository).findByPlayerId(playerId);
        verifyNoMoreInteractions(repository);
    }

    @Test
    void addGameToPlayer_delegatesAndSaves_whenLibraryExists() {
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        GameId gameId = new GameId(UUID.randomUUID());
        Library lib = mock(Library.class);

        when(repository.findByPlayerId(playerId)).thenReturn(Optional.of(lib));

        userContext.addGameToPlayer(playerId, gameId);

        verify(lib).addPurchasedGame(gameId);
        verify(repository).save(lib);
    }
}