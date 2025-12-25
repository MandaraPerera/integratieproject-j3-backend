package be.kdg.ip.platform_service_backend.user.infrastructure.persistence.player.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface JpaPlayerRepository extends JpaRepository<JpaPlayerEntity, UUID> {
    Optional<JpaPlayerEntity> findByUsername(String username);
}
