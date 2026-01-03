package be.kdg.ip.platform_service_backend.user.infrastructure.persistence.notification;

import be.kdg.ip.platform_service_backend.shared.domain.NotificationId;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import be.kdg.ip.platform_service_backend.user.domain.notification.Notification;
import be.kdg.ip.platform_service_backend.user.domain.notification.NotificationRepository;
import be.kdg.ip.platform_service_backend.user.infrastructure.persistence.notification.jpa.JpaNotificationEntity;
import be.kdg.ip.platform_service_backend.user.infrastructure.persistence.notification.jpa.JpaNotificationRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class DbNotificationRepository implements NotificationRepository {
    private final JpaNotificationRepository jpaNotificationRepository;

    public DbNotificationRepository(JpaNotificationRepository jpaNotificationRepository) {
        this.jpaNotificationRepository = jpaNotificationRepository;
    }

    @Override
    public Optional<Notification> findById(NotificationId id) {
        return jpaNotificationRepository.findById(id.id())
                .map(JpaNotificationEntity::toDomain);
    }

    @Override
    public List<Notification> findByPlayerId(PlayerId playerId) {
        return jpaNotificationRepository.findByPlayerId(playerId.id())
                .stream()
                .map(JpaNotificationEntity::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void save(Notification notification) {
        jpaNotificationRepository.save(JpaNotificationEntity.fromDomain(notification));
    }

    @Override
    public void delete(Notification notification) {
        jpaNotificationRepository.deleteById(notification.getId().id());
    }
}
