package be.kdg.ip.platform_service_backend.user.infrastructure.persistence.notification.jpa;

import be.kdg.ip.platform_service_backend.shared.domain.NotificationId;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import be.kdg.ip.platform_service_backend.user.domain.notification.Notification;
import be.kdg.ip.platform_service_backend.user.domain.notification.NotificationType;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "notifications")
public class JpaNotificationEntity {

    @Id
    private UUID id;

    @Column(nullable = false)
    private UUID playerId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NotificationType type;

    @Column(nullable = false)
    private String message;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private boolean read;

    protected JpaNotificationEntity() {}

    public JpaNotificationEntity(UUID id,
                                 UUID playerId,
                                 NotificationType type,
                                 String message,
                                 LocalDateTime createdAt,
                                 boolean read) {
        this.id = id;
        this.playerId = playerId;
        this.type = type;
        this.message = message;
        this.createdAt = createdAt;
        this.read = read;
    }

    public static JpaNotificationEntity fromDomain(Notification notification) {
        return new JpaNotificationEntity(
                notification.getId().id(),
                notification.getPlayerId().id(),
                notification.getType(),
                notification.getMessage(),
                notification.getCreatedAt(),
                notification.isRead()
        );
    }

    public Notification toDomain() {
        return new Notification(
                new NotificationId(id),
                new PlayerId(playerId),
                type,
                message,
                createdAt,
                read
        );
    }
}
