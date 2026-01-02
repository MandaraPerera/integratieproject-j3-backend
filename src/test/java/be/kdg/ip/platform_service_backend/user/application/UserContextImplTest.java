package be.kdg.ip.platform_service_backend.user.application;

import be.kdg.ip.platform_service_backend.shared.domain.GameId;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import be.kdg.ip.platform_service_backend.user.domain.library.Library;
import be.kdg.ip.platform_service_backend.user.domain.library.LibraryRepository;
import be.kdg.ip.platform_service_backend.user.domain.player.PlayerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class UserContextImplTest {

    private LibraryRepository libraryRepository;
    private UserContextImpl userContext;

    @BeforeEach
    void setUp() {
        libraryRepository = mock(LibraryRepository.class);
        PlayerRepository playerRepository = mock(PlayerRepository.class);
        userContext = new UserContextImpl(libraryRepository, playerRepository);
    }

    @Test
    void addGameToPlayer_addsPurchasedGame_andSaves_whenLibraryExists() {
        // Arrange
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        GameId gameId = new GameId(UUID.randomUUID());
        Library library = mock(Library.class);

        when(libraryRepository.findByPlayerId(playerId)).thenReturn(Optional.of(library));

        // Act
        userContext.addGameToPlayer(playerId, gameId);

        // Assert
        verify(libraryRepository).findByPlayerId(playerId);
        verify(library).addPurchasedGame(gameId);
        verify(libraryRepository).save(library);
        verifyNoMoreInteractions(libraryRepository, library);
    }

    @Test
    void addGameToPlayer_throws_whenLibraryMissing() {
        // Arrange
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        GameId gameId = new GameId(UUID.randomUUID());

        when(libraryRepository.findByPlayerId(playerId)).thenReturn(Optional.empty());

        // Act + Assert
        assertThatThrownBy(() -> userContext.addGameToPlayer(playerId, gameId))
                .isInstanceOf(IllegalArgumentException.class);

        verify(libraryRepository).findByPlayerId(playerId);
        verifyNoMoreInteractions(libraryRepository);
    }
}
