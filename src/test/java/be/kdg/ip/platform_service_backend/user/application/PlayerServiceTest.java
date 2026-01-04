package be.kdg.ip.platform_service_backend.user.application;

import be.kdg.ip.platform_service_backend.game.GameContext;
import be.kdg.ip.platform_service_backend.shared.domain.LibraryId;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import be.kdg.ip.platform_service_backend.shared.exception.NotFoundException;
import be.kdg.ip.platform_service_backend.user.api.dto.NotificationSettingDto;
import be.kdg.ip.platform_service_backend.user.api.dto.UpdateNotificationDto;
import be.kdg.ip.platform_service_backend.user.api.response.PlayerStatsResponse;
import be.kdg.ip.platform_service_backend.user.domain.library.Library;
import be.kdg.ip.platform_service_backend.user.domain.player.Country;
import be.kdg.ip.platform_service_backend.user.domain.player.Gender;
import be.kdg.ip.platform_service_backend.user.domain.player.Player;
import be.kdg.ip.platform_service_backend.user.domain.player.PlayerRepository;
import be.kdg.ip.platform_service_backend.user.domain.player.exception.PlayerUsernameNotFoundException;
import be.kdg.ip.platform_service_backend.user.domain.setting.Setting;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class PlayerServiceTest {

    private PlayerRepository playerRepository;
    private LibraryService libraryService;
    private GameContext gameContext;
    private PlayerService playerService;

    @BeforeEach
    void setUp() {
        playerRepository = mock(PlayerRepository.class);
        libraryService = mock(LibraryService.class);
        gameContext = mock(GameContext.class);
        playerService = new PlayerService(playerRepository, libraryService, gameContext);
    }

    @Test
    void findById_returnsPlayer_whenFound() {
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        Player player = mock(Player.class);

        when(playerRepository.findById(playerId)).thenReturn(Optional.of(player));

        Player found = playerService.findById(playerId);

        assertThat(found).isSameAs(player);
        verify(playerRepository).findById(playerId);
        verifyNoMoreInteractions(playerRepository, libraryService);
    }

    @Test
    void findById_throwsNotFound_whenMissing() {
        PlayerId playerId = mock(PlayerId.class);
        NotFoundException nf = new NotFoundException("Player not found");
        when(playerId.notFound()).thenReturn(nf);
        when(playerRepository.findById(playerId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> playerService.findById(playerId))
                .isSameAs(nf);

        verify(playerRepository).findById(playerId);
        verifyNoMoreInteractions(playerRepository, libraryService);
    }

    @Test
    void findOtherPlayer_returnsPlayer_whenFound() {
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        Player player = mock(Player.class);

        when(playerRepository.findById(playerId)).thenReturn(Optional.of(player));

        Player found = playerService.findOtherPlayer(playerId);

        assertThat(found).isSameAs(player);
        verify(playerRepository).findById(playerId);
        verifyNoMoreInteractions(playerRepository, libraryService);
    }

    @Test
    void registerPlayerFromKeycloak_createsLibrary_andSavesPlayer() {
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        Library library = mock(Library.class);
        LibraryId libraryId = new LibraryId(UUID.randomUUID());

        when(libraryService.createForPlayer(playerId)).thenReturn(library);
        when(library.getId()).thenReturn(libraryId);

        playerService.registerPlayerFromKeycloak(playerId, "alice", "alice@test.com", "Alice", "A");

        ArgumentCaptor<Player> captor = ArgumentCaptor.forClass(Player.class);
        verify(libraryService).createForPlayer(playerId);
        verify(playerRepository).save(captor.capture());

        Player saved = captor.getValue();
        assertThat(saved.getId()).isEqualTo(playerId);
        assertThat(saved.getUsername()).isEqualTo("alice");
        assertThat(saved.getEmail()).isEqualTo("alice@test.com");
        assertThat(saved.getFirstName()).isEqualTo("Alice");
        assertThat(saved.getLastName()).isEqualTo("A");
        assertThat(saved.getLibraryId()).isEqualTo(libraryId);

        assertThat(saved.getBirthDate()).isNull();
        assertThat(saved.getCountry()).isNull();
        assertThat(saved.getGender()).isNull();

        verifyNoMoreInteractions(playerRepository, libraryService);
    }

    @Test
    void findByUsername_returnsPlayer_whenFound() {
        Player player = mock(Player.class);
        when(playerRepository.findByUsername("alice")).thenReturn(Optional.of(player));

        Player found = playerService.findByUsername("alice");

        assertThat(found).isSameAs(player);
        verify(playerRepository).findByUsername("alice");
        verifyNoMoreInteractions(playerRepository, libraryService);
    }

    @Test
    void findByUsername_throws_whenMissing() {
        when(playerRepository.findByUsername("missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> playerService.findByUsername("missing"))
                .isInstanceOf(PlayerUsernameNotFoundException.class);

        verify(playerRepository).findByUsername("missing");
        verifyNoMoreInteractions(playerRepository, libraryService);
    }

    @Test
    void updateProfileFromKeycloak_updatesFields_andSaves() {
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        LibraryId libraryId = new LibraryId(UUID.randomUUID());

        Player player = new Player(
                playerId,
                "alice",
                "old@test.com",
                "OldFirst",
                "OldLast",
                null,
                null,
                null,
                libraryId
        );

        when(playerRepository.findById(playerId)).thenReturn(Optional.of(player));

        playerService.updateProfileFromKeycloak(playerId, "new@test.com", "NewFirst", "NewLast");

        assertThat(player.getEmail()).isEqualTo("new@test.com");
        assertThat(player.getFirstName()).isEqualTo("NewFirst");
        assertThat(player.getLastName()).isEqualTo("NewLast");

        verify(playerRepository).findById(playerId);
        verify(playerRepository).save(player);
        verifyNoMoreInteractions(playerRepository, libraryService);
    }

    @Test
    void updatePlayerProfile_updatesProfile_andSaves_andReturnsPlayer() {
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        LibraryId libraryId = new LibraryId(UUID.randomUUID());

        Player player = Player.create(playerId, "alice", "alice@test.com", "Alice", "A", libraryId);

        when(playerRepository.findById(playerId)).thenReturn(Optional.of(player));

        LocalDate birthDate = LocalDate.of(1999, 12, 31);
        Country country = Country.BELGIUM;
        Gender gender = Gender.FEMALE;

        Player updated = playerService.updatePlayerProfile(playerId, birthDate, country, gender);

        assertThat(updated).isSameAs(player);
        assertThat(player.getBirthDate()).isEqualTo(birthDate);
        assertThat(player.getCountry()).isEqualTo(country);
        assertThat(player.getGender()).isEqualTo(gender);

        verify(playerRepository).findById(playerId);
        verify(playerRepository).save(player);
        verifyNoMoreInteractions(playerRepository, libraryService);
    }

    @Test
    void updatePlayerProfile_throws_whenReturnedPlayerIdDoesNotMatchPath() {
        PlayerId requestedId = new PlayerId(UUID.randomUUID());
        PlayerId actualId = new PlayerId(UUID.randomUUID());

        Player player = Player.create(
                actualId,
                "alice",
                "alice@test.com",
                "Alice",
                "A",
                new LibraryId(UUID.randomUUID())
        );

        when(playerRepository.findById(requestedId)).thenReturn(Optional.of(player));

        assertThatThrownBy(() -> playerService.updatePlayerProfile(
                requestedId,
                LocalDate.now(),
                Country.BELGIUM,
                Gender.MALE
        )).isInstanceOf(IllegalArgumentException.class)
          .hasMessageContaining("PlayerId does not match");

        verify(playerRepository).findById(requestedId);
        verify(playerRepository, never()).save(any(Player.class));
        verifyNoMoreInteractions(playerRepository, libraryService);
    }

    @Test
    void getSettingForPlayer() {
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        Player player = mock(Player.class);

        Setting setting = new Setting(true, false, true);
        when(player.getSetting()).thenReturn(setting);
        when(playerRepository.findById(playerId)).thenReturn(Optional.of(player));

        Setting result = playerService.getSettingForPlayer(playerId);

        assertThat(result).isSameAs(setting);
        verify(playerRepository).findById(playerId);
    }


    @Test
    void getNotificationsFromPlayer() {
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        Player player = mock(Player.class);

        Setting setting = new Setting(true, false, true);
        when(player.getSetting()).thenReturn(setting);
        when(playerRepository.findById(playerId)).thenReturn(Optional.of(player));

        NotificationSettingDto dto = playerService.getNotificationsFromPlayer(playerId);

        assertThat(dto.turnNotificationInGame()).isTrue();
        assertThat(dto.friendRequestNotificationInGame()).isFalse();
        assertThat(dto.friendRequestNotificationEmail()).isTrue();
    }

    @Test
    void updateNotifications() {
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        LibraryId libraryId = new LibraryId(UUID.randomUUID());

        Player player = Player.create(
                playerId,
                "alice",
                "alice@test.com",
                "Alice",
                "A",
                libraryId
        );

        UpdateNotificationDto request = new UpdateNotificationDto(false, true, false);

        when(playerRepository.findById(playerId)).thenReturn(Optional.of(player));

        NotificationSettingDto dto = playerService.updateNotifications(playerId, request);

        assertThat(dto.turnNotificationInGame()).isFalse();
        assertThat(dto.friendRequestNotificationInGame()).isTrue();
        assertThat(dto.friendRequestNotificationEmail()).isFalse();

        verify(playerRepository, times(2)).findById(playerId);
        verify(playerRepository).save(player);
    }

    @Test
    void getStats_returnsPlayedWonDrawn_fromGameContext() {
        // Arrange
        PlayerId playerId = new PlayerId(UUID.randomUUID());

        when(gameContext.getGamesPlayedByPlayer(playerId)).thenReturn(12L);
        when(gameContext.getGamesWonByPlayer(playerId)).thenReturn(7L);
        when(gameContext.getGamesDrawnByPlayer(playerId)).thenReturn(3L);

        // Act
        PlayerStatsResponse stats = playerService.getStats(playerId);

        // Assert
        assertThat(stats).isEqualTo(new PlayerStatsResponse(12L, 7L, 3L));

        verify(gameContext).getGamesPlayedByPlayer(playerId);
        verify(gameContext).getGamesWonByPlayer(playerId);
        verify(gameContext).getGamesDrawnByPlayer(playerId);
        verifyNoMoreInteractions(gameContext);
        verifyNoInteractions(playerRepository, libraryService);
    }
}
