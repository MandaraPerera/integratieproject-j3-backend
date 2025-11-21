package be.kdg.ip.platform_service_backend.games.infrastructure.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.UUID;

public interface JpaGameRepository extends JpaRepository<JpaGameEntity, UUID> {

    @Query("SELECT DISTINCT g FROM JpaGameEntity g")
    Collection<JpaGameEntity> findAllGames();
}
