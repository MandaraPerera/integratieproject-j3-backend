package be.kdg.ip.platform_service_backend.user.infrastructure.persistence.notification.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface JpaNotificationRepository extends JpaRepository<JpaNotificationEntity, UUID> {
    List<JpaNotificationEntity> findByPlayerId(UUID playerId);
}
