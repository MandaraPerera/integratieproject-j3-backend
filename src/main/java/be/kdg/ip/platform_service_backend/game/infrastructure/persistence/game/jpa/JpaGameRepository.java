package be.kdg.ip.platform_service_backend.game.infrastructure.persistence.game.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface JpaGameRepository extends JpaRepository<JpaGameEntity, UUID> {
    List<JpaGameEntity> findAllByIsActiveTrue();

    boolean existsByUrl(String url);
}
