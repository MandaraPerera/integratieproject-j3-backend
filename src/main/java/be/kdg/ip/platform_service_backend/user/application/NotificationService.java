package be.kdg.ip.platform_service_backend.user.application;

import be.kdg.ip.platform_service_backend.shared.domain.NotificationId;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import be.kdg.ip.platform_service_backend.user.domain.notification.Notification;
import be.kdg.ip.platform_service_backend.user.domain.notification.NotificationRepository;
import be.kdg.ip.platform_service_backend.user.domain.notification.NotificationType;
import be.kdg.ip.platform_service_backend.user.domain.player.Player;
import be.kdg.ip.platform_service_backend.user.domain.player.PlayerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class NotificationService {
    private final NotificationRepository notificationRepository;
    private final PlayerRepository playerRepository;

    public NotificationService(NotificationRepository notificationRepository,
                               PlayerRepository playerRepository) {
        this.notificationRepository = notificationRepository;
        this.playerRepository = playerRepository;
    }

    public void createNotification(PlayerId playerId,
                                   NotificationType type,
                                   String message) {

        Player player = playerRepository.findById(playerId)
                .orElseThrow(playerId::notFound);

        if (!player.allowsNotification(type)) {
            return;
        }

        Notification notification = Notification.create(
                NotificationId.create(),
                playerId,
                type,
                message
        );

        notificationRepository.save(notification);
    }

    public void markNotificationAsRead(NotificationId notificationId,
                                       PlayerId playerId) {

        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow();

        notification.markAsRead(playerId);
        notificationRepository.save(notification);
    }

    public List<Notification> getNotificationsForPlayer(PlayerId playerId) {
        return notificationRepository.findByPlayerId(playerId);
    }

    public void deleteNotification(NotificationId notificationId,
                                   PlayerId playerId) {

        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow();

        notificationRepository.delete(notification);
    }

    public void platformNotification(String message){
        List<Player> players = playerRepository.findAll();

        for (Player player : players){
            Notification notification = Notification.create(
                    NotificationId.create(),
                    player.getId(),
                    NotificationType.PLATFORM_ANNOUNCEMENT,
                    message
            );
            notificationRepository.save(notification);
        }
    }
}
