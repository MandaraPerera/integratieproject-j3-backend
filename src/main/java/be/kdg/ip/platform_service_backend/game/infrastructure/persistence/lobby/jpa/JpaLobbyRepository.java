package be.kdg.ip.platform_service_backend.game.infrastructure.persistence.lobby.jpa;

import be.kdg.ip.platform_service_backend.game.domain.lobby.LobbyStatus;
import be.kdg.ip.platform_service_backend.game.infrastructure.persistence.game.jpa.JpaGameEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JpaLobbyRepository extends JpaRepository<JpaLobbyEntity, UUID> {
    List<JpaLobbyEntity> findAllByIsMatchmakingOpenTrueAndStatusAndGame_Id(
            LobbyStatus status,
            UUID gameId
    );

    boolean existsByLobbyPlayers_PlayerIdAndStatusNot(UUID playerId, LobbyStatus status);

    Optional<JpaLobbyEntity> findByLobbyPlayers_PlayerIdAndStatusNot(UUID playerId, LobbyStatus status);

    Optional<JpaLobbyEntity> findByGameSessions_Id(UUID sessionId);

    UUID game(JpaGameEntity game);
}
