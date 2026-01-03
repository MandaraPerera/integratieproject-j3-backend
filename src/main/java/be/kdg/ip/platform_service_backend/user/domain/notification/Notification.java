package be.kdg.ip.platform_service_backend.user.domain.notification;

import be.kdg.ip.platform_service_backend.shared.domain.NotificationId;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import lombok.Getter;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;
import org.springframework.util.Assert;

import java.time.LocalDateTime;

@Getter
@AggregateRoot
public class Notification {

    @Identity
    private final NotificationId id;

    private final PlayerId playerId;

    private final NotificationType type;

    private final String message;

    private final LocalDateTime createdAt;

    private boolean read;

    public Notification(NotificationId id,
                        PlayerId playerId,
                        NotificationType type,
                        String message,
                        LocalDateTime createdAt,
                        boolean read) {

        Assert.notNull(id, "NotificationId cannot be null");
        Assert.notNull(playerId, "PlayerId cannot be null");
        Assert.notNull(type, "NotificationType cannot be null");
        Assert.hasText(message, "Message cannot be empty");
        Assert.notNull(createdAt, "CreatedAt cannot be null");

        this.id = id;
        this.playerId = playerId;
        this.type = type;
        this.message = message;
        this.createdAt = createdAt;
        this.read = read;
    }

    public static Notification create(NotificationId id,
                                      PlayerId playerId,
                                      NotificationType type,
                                      String message) {

        return new Notification(
                id,
                playerId,
                type,
                message,
                LocalDateTime.now(),
                false
        );
    }

    public void markAsRead(PlayerId requester) {
        Assert.notNull(requester, "Requester cannot be null");

        if (!this.playerId.equals(requester)) {
            throw new IllegalStateException(
                    "Only the owner of the notification can mark it as read"
            );
        }

        if (!this.read) {
            this.read = true;
        }
    }

    public boolean isUnread() {
        return !this.read;
    }

    public boolean belongsTo(PlayerId playerId) {
        return this.playerId.equals(playerId);
    }
}
