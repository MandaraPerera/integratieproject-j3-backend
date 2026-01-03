package be.kdg.ip.platform_service_backend.user.api.dto;

public record NotificationSettingDto(boolean turnNotificationInGame,
                                     boolean friendRequestNotificationInGame,
                                     boolean friendRequestNotificationEmail) {
}
