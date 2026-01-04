package be.kdg.ip.platform_service_backend.user.domain.notification;

import be.kdg.ip.platform_service_backend.shared.domain.NotificationId;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.*;

class NotificationTest {

    @Test
    void create() {
        Notification notification = Notification.create(
                NotificationId.create(),
                new PlayerId(UUID.randomUUID()),
                NotificationType.PLATFORM_ANNOUNCEMENT,
                "Discount!"
        );

        assertThat(notification.isRead()).isFalse();
    }

    @Test
    void markAsRead() {
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        Notification notification = Notification.create(
                NotificationId.create(),
                playerId,
                NotificationType.PLATFORM_ANNOUNCEMENT,
                "Discount!"
        );

        notification.markAsRead(playerId);

        assertThat(notification.isRead()).isTrue();
    }

    @Test
    void isRead() {
        Notification notification = Notification.create(
                NotificationId.create(),
                new PlayerId(UUID.randomUUID()),
                NotificationType.PLATFORM_ANNOUNCEMENT,
                "Discount!"
        );

        assertThat(notification.isRead()).isFalse();
    }

}
