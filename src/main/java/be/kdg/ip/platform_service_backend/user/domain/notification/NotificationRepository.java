package be.kdg.ip.platform_service_backend.user.domain.notification;

import be.kdg.ip.platform_service_backend.shared.domain.NotificationId;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import org.jmolecules.ddd.annotation.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface NotificationRepository {

    Optional<Notification> findById(NotificationId id);

    List<Notification> findByPlayerId(PlayerId playerId);

    void save(Notification notification);

    void delete(Notification notification);
}
