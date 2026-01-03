package be.kdg.ip.platform_service_backend.user.api;

import be.kdg.ip.platform_service_backend.shared.domain.NotificationId;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import be.kdg.ip.platform_service_backend.user.api.dto.NotificationDto;
import be.kdg.ip.platform_service_backend.user.api.dto.PlatformNotificationDto;
import be.kdg.ip.platform_service_backend.user.application.NotificationService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping("/me")
    public List<NotificationDto> getMyNotifications(Authentication authentication) {
        Jwt jwt = (Jwt) authentication.getPrincipal();
        UUID playerId = UUID.fromString(jwt.getSubject());

        return notificationService
                .getNotificationsForPlayer(new PlayerId(playerId))
                .stream()
                .map(NotificationDto::from)
                .toList();
    }

    @PatchMapping("/{notificationId}/read")
    public void markAsRead(@PathVariable UUID notificationId,
                           Authentication authentication) {

        Jwt jwt = (Jwt) authentication.getPrincipal();
        UUID playerId = UUID.fromString(jwt.getSubject());

        notificationService.markNotificationAsRead(
                new NotificationId(notificationId),
                new PlayerId(playerId)
        );
    }

    @DeleteMapping("/{notificationId}")
    public void deleteNotification(@PathVariable UUID notificationId,
                                   Authentication authentication) {

        Jwt jwt = (Jwt) authentication.getPrincipal();
        UUID playerId = UUID.fromString(jwt.getSubject());

        notificationService.deleteNotification(
                new NotificationId(notificationId),
                new PlayerId(playerId)
        );
    }

    @PostMapping("/platform")
    @PreAuthorize("hasAuthority('moderator')")
    public void platformNotification(@RequestBody PlatformNotificationDto message){
        notificationService.platformNotification(message.message());
    }
}
