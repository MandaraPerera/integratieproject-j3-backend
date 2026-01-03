package be.kdg.ip.platform_service_backend.user.api;

import be.kdg.ip.platform_service_backend.config.SecurityConfig;
import be.kdg.ip.platform_service_backend.shared.domain.LibraryId;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import be.kdg.ip.platform_service_backend.user.api.dto.NotificationSettingDto;
import be.kdg.ip.platform_service_backend.user.api.dto.PlayerDto;
import be.kdg.ip.platform_service_backend.user.api.dto.UpdateNotificationDto;
import be.kdg.ip.platform_service_backend.user.api.request.UpdatePlayerProfileRequest;
import be.kdg.ip.platform_service_backend.user.api.response.PlayerStatsResponse;
import be.kdg.ip.platform_service_backend.user.application.PlayerService;
import be.kdg.ip.platform_service_backend.user.domain.player.Country;
import be.kdg.ip.platform_service_backend.user.domain.player.Gender;
import be.kdg.ip.platform_service_backend.user.domain.player.Player;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PlayerController.class)
@Import(SecurityConfig.class)
class PlayerControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @MockitoBean
    PlayerService playerService;

    @MockitoBean
    JwtDecoder jwtDecoder;

    @Test
    void getPlayer_returnsDto() throws Exception {
        UUID playerUuid = UUID.randomUUID();
        PlayerId playerId = new PlayerId(playerUuid);

        Player player = new Player(
                playerId,
                "me-user",
                "me@test.local",
                "Me",
                "User",
                LocalDate.of(2000, 1, 2),
                Country.BELGIUM,
                Gender.MALE,
                LibraryId.create()
        );

        when(playerService.findById(argThat(pid -> pid.id().equals(playerUuid)))).thenReturn(player);

        String expected = objectMapper.writeValueAsString(PlayerDto.from(player));

        mockMvc.perform(get("/api/players")
                        .with(jwt().jwt(j -> j.subject(playerUuid.toString()))))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().json(expected));

        verify(playerService).findById(any(PlayerId.class));
        verifyNoMoreInteractions(playerService);
    }

    @Test
    void getPlayer_returns401_whenUnauthenticated() throws Exception {
        mockMvc.perform(get("/api/players"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(playerService);
    }

    @Test
    void getOtherPlayer_returnsDto() throws Exception {
        UUID otherUuid = UUID.randomUUID();
        PlayerId otherId = new PlayerId(otherUuid);

        Player player = new Player(
                otherId,
                "other-user",
                "other@test.local",
                "Other",
                "User",
                LocalDate.of(1999, 5, 6),
                Country.BELGIUM,
                Gender.FEMALE,
                LibraryId.create()
        );

        when(playerService.findOtherPlayer(argThat(pid -> pid.id().equals(otherUuid)))).thenReturn(player);

        String expected = objectMapper.writeValueAsString(PlayerDto.from(player));

        mockMvc.perform(get("/api/players/{playerId}", otherUuid))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().json(expected));

        verify(playerService).findOtherPlayer(any(PlayerId.class));
        verifyNoMoreInteractions(playerService);
    }

    @Test
    void getOtherPlayer_returns400_whenPlayerIdNotUuid() throws Exception {
        mockMvc.perform(get("/api/players/{playerId}", "not-a-uuid"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(playerService);
    }

    @Test
    void updatePlayerProfile_returnsDto() throws Exception {
        UUID playerUuid = UUID.randomUUID();
        PlayerId playerId = new PlayerId(playerUuid);

        UpdatePlayerProfileRequest request = new UpdatePlayerProfileRequest(
                LocalDate.of(1995, 3, 4),
                Country.BELGIUM,
                Gender.MALE
        );

        Player updated = new Player(
                playerId,
                "me-user",
                "me@test.local",
                "Me",
                "User",
                request.birthDate(),
                request.country(),
                request.gender(),
                LibraryId.create()
        );

        when(playerService.updatePlayerProfile(
                argThat(pid -> pid.id().equals(playerUuid)),
                eq(request.birthDate()),
                eq(request.country()),
                eq(request.gender())
        )).thenReturn(updated);

        String expected = objectMapper.writeValueAsString(PlayerDto.from(updated));

        mockMvc.perform(patch("/api/players")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .with(jwt().jwt(j -> j.subject(playerUuid.toString()))))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().json(expected));

        verify(playerService).updatePlayerProfile(any(PlayerId.class), any(LocalDate.class), any(Country.class), any(Gender.class));
        verifyNoMoreInteractions(playerService);
    }

    @Test
    void updatePlayerProfile_returns401_whenUnauthenticated() throws Exception {
        UpdatePlayerProfileRequest request = new UpdatePlayerProfileRequest(
                LocalDate.of(1995, 3, 4),
                Country.BELGIUM,
                Gender.MALE
        );

        mockMvc.perform(patch("/api/players")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(playerService);
    }

    @Test
    void getMyNotifications() throws Exception {
        UUID playerUuid = UUID.randomUUID();
        PlayerId playerId = new PlayerId(playerUuid);

        when(playerService.getNotificationsFromPlayer(any(PlayerId.class)))
                .thenReturn(new NotificationSettingDto(true, false, true));

        mockMvc.perform(get("/api/players/me/notifications")
                        .with(jwt().jwt(j -> j.subject(playerUuid.toString()))))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().json("""
                {
                  "turnNotificationInGame": true,
                  "friendRequestNotificationInGame": false,
                  "friendRequestNotificationEmail": true
                }
            """));

        verify(playerService).getNotificationsFromPlayer(any(PlayerId.class));
        verifyNoMoreInteractions(playerService);
    }


    @Test
    void updateMyNotifications() throws Exception {
        UUID playerUuid = UUID.randomUUID();

        UpdateNotificationDto request = new UpdateNotificationDto(true, true, false);

        when(playerService.updateNotifications(any(PlayerId.class), eq(request)))
                .thenReturn(new NotificationSettingDto(true, true, false));

        mockMvc.perform(patch("/api/players/me/notificationsUpdate")
                        .with(jwt().jwt(j -> j.subject(playerUuid.toString())))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        verify(playerService).updateNotifications(any(PlayerId.class), eq(request));
        verifyNoMoreInteractions(playerService);
    }

    @Test
    void getPlayerStats_returnsStats() throws Exception {
        // Arrange
        UUID playerUuid = UUID.randomUUID();

        PlayerStatsResponse stats = mock(PlayerStatsResponse.class);
        when(playerService.getStats(argThat(pid -> pid.id().equals(playerUuid))))
                .thenReturn(stats);

        // Act + Assert
        mockMvc.perform(get("/api/players/stats")
                        .with(jwt().jwt(j -> j.subject(playerUuid.toString()))))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));

        verify(playerService).getStats(any(PlayerId.class));
        verifyNoMoreInteractions(playerService);
    }

    @Test
    void getPlayerStats_returns401_whenUnauthenticated() throws Exception {
        mockMvc.perform(get("/api/players/stats"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(playerService);
    }
}
