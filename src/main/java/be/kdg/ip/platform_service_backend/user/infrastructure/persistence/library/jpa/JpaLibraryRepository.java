package be.kdg.ip.platform_service_backend.user.infrastructure.persistence.library.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface JpaLibraryRepository extends JpaRepository<JpaLibraryEntity, UUID> {
    Optional<JpaLibraryEntity> findByPlayerId(UUID playerId);
}
