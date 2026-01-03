package be.kdg.ip.platform_service_backend.user.api;

import be.kdg.ip.platform_service_backend.config.SecurityConfig;
import be.kdg.ip.platform_service_backend.shared.domain.NotificationId;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import be.kdg.ip.platform_service_backend.user.api.dto.NotificationDto;
import be.kdg.ip.platform_service_backend.user.api.dto.PlatformNotificationDto;
import be.kdg.ip.platform_service_backend.user.application.NotificationService;
import be.kdg.ip.platform_service_backend.user.domain.notification.Notification;
import be.kdg.ip.platform_service_backend.user.domain.notification.NotificationType;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(NotificationController.class)
@Import(SecurityConfig.class)
class NotificationControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @MockitoBean
    NotificationService notificationService;

    @MockitoBean
    JwtDecoder jwtDecoder;

    @Test
    void getMyNotifications_returnsNotifications() throws Exception {
        UUID playerUuid = UUID.randomUUID();
        PlayerId playerId = new PlayerId(playerUuid);

        Notification notification = new Notification(
                NotificationId.create(),
                playerId,
                NotificationType.PLATFORM_ANNOUNCEMENT,
                "Test message",
                LocalDateTime.now(),
                false
        );

        when(notificationService.getNotificationsForPlayer(any(PlayerId.class)))
                .thenReturn(List.of(notification));

        String expectedJson = objectMapper.writeValueAsString(
                List.of(NotificationDto.from(notification))
        );

        mockMvc.perform(get("/api/notifications/me")
                        .with(jwt().jwt(j -> j.subject(playerUuid.toString()))))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().json(expectedJson));

        verify(notificationService).getNotificationsForPlayer(any(PlayerId.class));
        verifyNoMoreInteractions(notificationService);
    }

    @Test
    void markAsRead_callsService() throws Exception {
        UUID playerUuid = UUID.randomUUID();
        UUID notificationUuid = UUID.randomUUID();

        mockMvc.perform(patch("/api/notifications/{id}/read", notificationUuid)
                        .with(jwt().jwt(j -> j.subject(playerUuid.toString()))))
                .andExpect(status().isOk());

        verify(notificationService).markNotificationAsRead(
                any(NotificationId.class),
                any(PlayerId.class)
        );
        verifyNoMoreInteractions(notificationService);
    }

    @Test
    void deleteNotification_callsService() throws Exception {
        UUID playerUuid = UUID.randomUUID();
        UUID notificationUuid = UUID.randomUUID();

        mockMvc.perform(delete("/api/notifications/{id}", notificationUuid)
                        .with(jwt().jwt(j -> j.subject(playerUuid.toString()))))
                .andExpect(status().isOk());

        verify(notificationService).deleteNotification(
                any(NotificationId.class),
                any(PlayerId.class)
        );
        verifyNoMoreInteractions(notificationService);
    }

    @Test
    void platformNotification_allowedForModerator() throws Exception {
        PlatformNotificationDto dto =
                new PlatformNotificationDto("Platform announcement");

        mockMvc.perform(post("/api/notifications/platform")
                        .with(jwt().authorities(() -> "moderator"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk());

        verify(notificationService).platformNotification("Platform announcement");
        verifyNoMoreInteractions(notificationService);
    }

    @Test
    void platformNotification_returns403_whenNotModerator() throws Exception {
        PlatformNotificationDto dto =
                new PlatformNotificationDto("Not allowed");

        mockMvc.perform(post("/api/notifications/platform")
                        .with(jwt()) // geen moderator authority
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isForbidden());

        verifyNoInteractions(notificationService);
    }
}
