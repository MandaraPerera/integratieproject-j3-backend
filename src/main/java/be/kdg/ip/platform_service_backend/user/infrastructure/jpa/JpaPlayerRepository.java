package be.kdg.ip.platform_service_backend.user.infrastructure.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface JpaPlayerRepository extends JpaRepository<JpaPlayerEntity, UUID> {
}
