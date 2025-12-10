package be.kdg.ip.platform_service_backend.game.infrastructure.persistence.library.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface JpaLibraryRepository extends JpaRepository<JpaLibraryEntity, UUID> {
}
