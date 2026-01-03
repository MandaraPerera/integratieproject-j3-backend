package be.kdg.ip.platform_service_backend.user.application;

import be.kdg.ip.platform_service_backend.shared.domain.NotificationId;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import be.kdg.ip.platform_service_backend.user.domain.notification.Notification;
import be.kdg.ip.platform_service_backend.user.domain.notification.NotificationRepository;
import be.kdg.ip.platform_service_backend.user.domain.notification.NotificationType;
import be.kdg.ip.platform_service_backend.user.domain.player.Player;
import be.kdg.ip.platform_service_backend.user.domain.player.PlayerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class NotificationServiceTest {

    private NotificationRepository notificationRepository;
    private PlayerRepository playerRepository;
    private NotificationService notificationService;

    @BeforeEach
    void setUp() {
        notificationRepository = mock(NotificationRepository.class);
        playerRepository = mock(PlayerRepository.class);
        notificationService = new NotificationService(notificationRepository, playerRepository);
    }

    @Test
    void markNotificationAsRead_marksAndSavesNotification() {
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        NotificationId notificationId = new NotificationId(UUID.randomUUID());

        Notification notification = mock(Notification.class);

        when(notificationRepository.findById(notificationId))
                .thenReturn(Optional.of(notification));

        notificationService.markNotificationAsRead(notificationId, playerId);

        verify(notification).markAsRead(playerId);
        verify(notificationRepository).save(notification);
        verify(notificationRepository).findById(notificationId);
        verifyNoMoreInteractions(notificationRepository, playerRepository, notification);
    }

    @Test
    void getNotificationsForPlayer_returnsNotifications() {
        PlayerId playerId = new PlayerId(UUID.randomUUID());

        Notification n1 = mock(Notification.class);
        Notification n2 = mock(Notification.class);

        when(notificationRepository.findByPlayerId(playerId))
                .thenReturn(List.of(n1, n2));

        List<Notification> result =
                notificationService.getNotificationsForPlayer(playerId);

        assertThat(result).containsExactly(n1, n2);
        verify(notificationRepository).findByPlayerId(playerId);
        verifyNoMoreInteractions(notificationRepository, playerRepository);
    }

    @Test
    void deleteNotification_deletesNotification() {
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        NotificationId notificationId = new NotificationId(UUID.randomUUID());

        Notification notification = mock(Notification.class);

        when(notificationRepository.findById(notificationId))
                .thenReturn(Optional.of(notification));

        notificationService.deleteNotification(notificationId, playerId);

        verify(notificationRepository).findById(notificationId);
        verify(notificationRepository).delete(notification);
        verifyNoMoreInteractions(notificationRepository, playerRepository);
    }

    @Test
    void platformNotification_createsNotificationForEveryPlayer() {
        Player player1 = mock(Player.class);
        Player player2 = mock(Player.class);

        PlayerId id1 = new PlayerId(UUID.randomUUID());
        PlayerId id2 = new PlayerId(UUID.randomUUID());

        when(player1.getId()).thenReturn(id1);
        when(player2.getId()).thenReturn(id2);

        when(playerRepository.findAll())
                .thenReturn(List.of(player1, player2));

        ArgumentCaptor<Notification> captor =
                ArgumentCaptor.forClass(Notification.class);

        notificationService.platformNotification("Platform maintenance tonight");

        verify(playerRepository).findAll();
        verify(notificationRepository, times(2)).save(captor.capture());

        List<Notification> saved = captor.getAllValues();

        assertThat(saved).hasSize(2);
        assertThat(saved)
                .allMatch(n -> n.getType() == NotificationType.PLATFORM_ANNOUNCEMENT)
                .allMatch(n -> n.getMessage().equals("Platform maintenance tonight"))
                .extracting(Notification::getPlayerId)
                .containsExactlyInAnyOrder(id1, id2);

        verifyNoMoreInteractions(notificationRepository, playerRepository);
    }
}
