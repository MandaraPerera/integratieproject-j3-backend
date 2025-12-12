package be.kdg.ip.platform_service_backend.game.infrastructure.persistence.session.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface JpaGameSessionRepository extends JpaRepository<JpaGameSessionEntity, UUID> {
}
