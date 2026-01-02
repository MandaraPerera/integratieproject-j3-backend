package be.kdg.ip.platform_service_backend.user.api.dto;

public record UpdateNotificationDto(Boolean turnNotificationInGame,
                                    Boolean friendRequestNotificationInGame,
                                    Boolean friendRequestNotificationEmail) {
}
