package be.kdg.ip.platform_service_backend.user.application;

import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import be.kdg.ip.platform_service_backend.user.api.dto.PlayerProfileDto;
import be.kdg.ip.platform_service_backend.user.domain.player.Gender;
import be.kdg.ip.platform_service_backend.user.domain.player.Player;
import be.kdg.ip.platform_service_backend.user.domain.player.PlayerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.oauth2.jwt.Jwt;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PlayerProfileServiceTest {

    @Mock
    private PlayerRepository playerRepository;

    @InjectMocks
    private PlayerProfileService playerProfileService;

    private Jwt jwt;
    private PlayerId playerId;
    private Player player;
    private PlayerProfileDto defaultDto;

    @BeforeEach
    void setUp() {
        playerId = PlayerId.create();

        jwt = Jwt.withTokenValue("token")
                .header("alg", "none")
                .claim("sub", playerId.id().toString())
                .claim("email", "player@mail.com")
                .claim("preferred_username", "player123")
                .claim("name", "playerone")
                .build();

        player = mock(Player.class);

        defaultDto = new PlayerProfileDto(
                "Updated Name",
                "playertwo@mail.com",
                LocalDate.of(1995, 5, 5)
                        .atStartOfDay(ZoneOffset.UTC)
                        .toInstant(),
                "Netherlands",
                Gender.VROUW
        );
    }

    @Test
    void getProfileForAuthenticatedPlayer_WhenPlayerExists_ShouldReturnProfile() {
        // Arrange
        when(playerRepository.findById(playerId)).thenReturn(Optional.of(player));

        when(player.getName()).thenReturn("playerone");
        when(player.getEmail()).thenReturn("player@mail.com");
        when(player.getBirthDate()).thenReturn(
                LocalDate.of(1999, 9, 9)
                        .atStartOfDay(ZoneOffset.UTC)
                        .toInstant()
        );
        when(player.getCountry()).thenReturn("Belgium");
        when(player.getGender()).thenReturn(Gender.MAN);

        // Act
        PlayerProfileDto dto = playerProfileService.getProfileForAuthenticatedPlayer(jwt);

        // Assert
        assertNotNull(dto);
        assertEquals("playerone", dto.name());
        assertEquals("player@mail.com", dto.email());
        assertEquals(LocalDate.of(1999, 9, 9).atStartOfDay(ZoneOffset.UTC).toInstant(), dto.birthDate());
        assertEquals("Belgium", dto.country());
        assertEquals(Gender.MAN, dto.gender());

        verify(playerRepository).findById(playerId);
        verify(playerRepository, never()).save(any(Player.class));
    }

    @Test
    void updateProfileForAuthenticatedPlayer_WhenPlayerExists_ShouldUpdateAndSave() {
        // Arrange
        when(playerRepository.findById(playerId)).thenReturn(Optional.of(player));
        when(playerRepository.save(player)).thenReturn(player);

        // Act
        playerProfileService.updateProfileForAuthenticatedPlayer(jwt, defaultDto);

        // Assert
        verify(playerRepository).findById(playerId);
        verify(player).updateProfile(defaultDto.birthDate(), defaultDto.country(), defaultDto.gender());
        verify(playerRepository).save(player);
    }
}
