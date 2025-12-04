package be.kdg.ip.platform_service_backend.user.application;

import be.kdg.ip.platform_service_backend.game.domain.GameId;
import be.kdg.ip.platform_service_backend.user.api.dto.LibraryDto;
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
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class PlayerLibraryServiceTest {
    @Mock
    private PlayerRepository playerRepository;

    @InjectMocks
    private PlayerLibraryService playerLibraryService;

    private Jwt jwt;
    private UUID uuid;

    @BeforeEach
    void setUp() {
        uuid = UUID.randomUUID();

        jwt = Jwt.withTokenValue("token")
                .header("alg", "none")
                .claim("sub", uuid.toString())
                .claim("email", "Team6@mail.com")
                .claim("preferred_username", "Team6")
                .claim("name", "Ip3")
                .build();
    }

    @Test
    void getLibraryForAuthenticatedPlayer() {
        // Arrange
        PlayerId playerId = new PlayerId(uuid);
        Player player = mock(Player.class);
        Library library = mock(Library.class);

        when(playerRepository.findById(playerId)).thenReturn(Optional.of(player));
        when(player.getLibrary()).thenReturn(library);
        when(playerRepository.save(player)).thenReturn(player);

        // Act
        LibraryDto libraryDto = playerLibraryService.getLibraryForAuthenticatedPlayer(jwt);

        // Assert
        assertNotNull(libraryDto);
        verify(playerRepository).findById(playerId);
        verify(player).getLibrary();
        verify(playerRepository).save(player);
    }


    @Test
    void addGameToLibraryForAuthenticatedPlayer() {
        // Arrange
        PlayerId playerId = new PlayerId(uuid);
        Player player = mock(Player.class);
        GameId gameUuid = new GameId(UUID.randomUUID());

        when(playerRepository.findById(playerId)).thenReturn(Optional.of(player));
        when(playerRepository.save(player)).thenReturn(player);

        // Act
        playerLibraryService.addGameToLibraryForAuthenticatedPlayer(jwt, gameUuid.uuid());

        // Assert
        verify(playerRepository).findById(playerId);
        verify(player).addGameToLibrary(new GameId(gameUuid.uuid()));
        verify(playerRepository).save(player);
    }

}