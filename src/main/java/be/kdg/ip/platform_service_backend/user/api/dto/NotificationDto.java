package be.kdg.ip.platform_service_backend.user.api.dto;

import be.kdg.ip.platform_service_backend.user.domain.notification.Notification;

import java.time.Instant;
import java.util.UUID;

public record NotificationDto(UUID id,
                              UUID playerId,
                              String type,
                              String message,
                              boolean read,
                              Instant createdAt) {

    public static NotificationDto from(Notification notification) {
        return new NotificationDto(
                notification.getId().id(),
                notification.getPlayerId().id(),
                notification.getType().name(),
                notification.getMessage(),
                notification.isRead(),
                notification.getCreatedAt().atZone(java.time.ZoneId.systemDefault()).toInstant()
        );
    }

}
