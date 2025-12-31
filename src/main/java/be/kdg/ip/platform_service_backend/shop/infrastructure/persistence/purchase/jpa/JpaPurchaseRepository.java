package be.kdg.ip.platform_service_backend.shop.infrastructure.persistence.purchase.jpa;

import be.kdg.ip.platform_service_backend.shop.domain.purchase.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface JpaPurchaseRepository extends JpaRepository<JpaPurchaseEntity, UUID> {

    boolean existsByPlayerIdAndGameIdAndOrderStatus(UUID playerId, UUID gameId, OrderStatus orderStatus);
}
