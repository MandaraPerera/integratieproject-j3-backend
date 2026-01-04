package be.kdg.ip.platform_service_backend.user.application;

import be.kdg.ip.platform_service_backend.shared.domain.GameId;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import be.kdg.ip.platform_service_backend.shared.dto.PurchasePlayerDto;
import be.kdg.ip.platform_service_backend.shared.exception.NotFoundException;
import be.kdg.ip.platform_service_backend.user.domain.library.Library;
import be.kdg.ip.platform_service_backend.user.domain.library.LibraryRepository;
import be.kdg.ip.platform_service_backend.user.domain.player.Player;
import be.kdg.ip.platform_service_backend.user.domain.player.PlayerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class UserContextImplTest {

    private LibraryRepository libraryRepository;
    private PlayerRepository playerRepository;
    private LibraryService libraryService;
    private UserContextImpl userContext;

    @BeforeEach
    void setUp() {
        libraryRepository = mock(LibraryRepository.class);
        playerRepository = mock(PlayerRepository.class);
        libraryService = mock(LibraryService.class);
        userContext = new UserContextImpl(libraryRepository, playerRepository, libraryService);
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

        @Test
    void getCountryAndBirthdate_returnsDto_withNullCountry_whenCountryIsNull() {
        // Arrange
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        Player player = mock(Player.class);

        when(playerRepository.findById(playerId)).thenReturn(Optional.of(player));
        when(player.getCountry()).thenReturn(null);
        when(player.getBirthDate()).thenReturn(null);

        // Act
        PurchasePlayerDto dto = userContext.getCountryAndBirthdate(playerId);

        // Assert
        assertThat(dto).isEqualTo(new PurchasePlayerDto(null, null));

        verify(playerRepository).findById(playerId);
        verify(player).getCountry();
        verify(player).getBirthDate();
        verifyNoMoreInteractions(playerRepository, player);
        verifyNoInteractions(libraryRepository, libraryService);
    }

    @Test
    void getCountryAndBirthdate_returnsDto_withCountryName_whenCountryPresent() {
        // Arrange
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        Player player = mock(Player.class);

        when(playerRepository.findById(playerId)).thenReturn(Optional.of(player));
        when(player.getCountry()).thenReturn(be.kdg.ip.platform_service_backend.user.domain.player.Country.BELGIUM);
        when(player.getBirthDate()).thenReturn(null);

        // Act
        PurchasePlayerDto dto = userContext.getCountryAndBirthdate(playerId);

        // Assert
        assertThat(dto).isEqualTo(new PurchasePlayerDto("BELGIUM", null));

        verify(playerRepository).findById(playerId);
        verify(player, times(2)).getCountry();
        verify(player).getBirthDate();
        verifyNoMoreInteractions(playerRepository, player);
        verifyNoInteractions(libraryRepository, libraryService);
    }

    @Test
    void getCountryAndBirthdate_throwsNotFound_whenPlayerMissing() {
        // Arrange
        PlayerId playerId = mock(PlayerId.class);
        NotFoundException nf = new NotFoundException("player not found");
        when(playerId.notFound()).thenReturn(nf);
        when(playerRepository.findById(playerId)).thenReturn(Optional.empty());

        // Act + Assert
        assertThatThrownBy(() -> userContext.getCountryAndBirthdate(playerId))
                .isSameAs(nf);

        verify(playerRepository).findById(playerId);
        verifyNoMoreInteractions(playerRepository);
        verifyNoInteractions(libraryRepository, libraryService);
    }

    @Test
    void isNotPurchasedByPlayer_returnsTrue_whenLibraryServiceSaysNotPurchased() {
        // Arrange
        GameId gameId = new GameId(UUID.randomUUID());
        PlayerId playerId = new PlayerId(UUID.randomUUID());

        when(libraryService.isPurchasedForCurrentPlayer(gameId, playerId)).thenReturn(false);

        // Act
        boolean result = userContext.isNotPurchasedByPlayer(gameId, playerId);

        // Assert
        assertThat(result).isTrue();

        verify(libraryService).isPurchasedForCurrentPlayer(gameId, playerId);
        verifyNoMoreInteractions(libraryService);
        verifyNoInteractions(libraryRepository, playerRepository);
    }

    @Test
    void isNotPurchasedByPlayer_returnsFalse_whenLibraryServiceSaysPurchased() {
        // Arrange
        GameId gameId = new GameId(UUID.randomUUID());
        PlayerId playerId = new PlayerId(UUID.randomUUID());

        when(libraryService.isPurchasedForCurrentPlayer(gameId, playerId)).thenReturn(true);

        // Act
        boolean result = userContext.isNotPurchasedByPlayer(gameId, playerId);

        // Assert
        assertThat(result).isFalse();

        verify(libraryService).isPurchasedForCurrentPlayer(gameId, playerId);
        verifyNoMoreInteractions(libraryService);
        verifyNoInteractions(libraryRepository, playerRepository);
    }
}
