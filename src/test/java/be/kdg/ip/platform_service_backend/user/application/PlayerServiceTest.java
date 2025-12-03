package be.kdg.ip.platform_service_backend.user.application;

import be.kdg.ip.platform_service_backend.user.domain.library.Library;
import be.kdg.ip.platform_service_backend.user.domain.player.Player;
import be.kdg.ip.platform_service_backend.user.domain.player.PlayerId;
import be.kdg.ip.platform_service_backend.user.domain.player.PlayerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PlayerServiceTest {
    @Mock
    private PlayerRepository playerRepository;

    @InjectMocks
    private PlayerService playerService;

    @Test
    void findById() {
        // Arrange
        PlayerId playerId = mock(PlayerId.class);
        Player player = mock(Player.class);
        when(playerRepository.findById(playerId)).thenReturn(Optional.of(player));
        // Act
        Player foundPlayer = playerService.findById(playerId);
        // Assert
        assertEquals(player, foundPlayer);
        assertNotNull(foundPlayer);
    }

    @Test
    void findById_WhenPlayerNotFound_ShouldThrowException() {
        // Arrange
        PlayerId playerId = mock(PlayerId.class);
        when(playerRepository.findById(playerId)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(NoSuchElementException.class, () -> playerService.findById(playerId));
        verify(playerRepository).findById(playerId);
    }


    @Test
    void getLibraryFromPlayer() {
        // Arrange
        PlayerId playerId = mock(PlayerId.class);
        Library library = mock(Library.class);

        when(playerRepository.getLibraryFromPlayer(playerId)).thenReturn(Optional.of(library));

        // Act
        Library found = playerService.getLibraryFromPlayer(playerId);

        // Assert
        assertEquals(library, found);
        assertNotNull(found);
        verify(playerRepository).getLibraryFromPlayer(playerId);
    }
}
