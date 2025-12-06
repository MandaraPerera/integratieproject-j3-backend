package be.kdg.ip.platform_service_backend.game.infrastructure.lobby;

import be.kdg.ip.platform_service_backend.game.domain.game.GameId;
import be.kdg.ip.platform_service_backend.game.domain.lobby.Lobby;
import be.kdg.ip.platform_service_backend.game.domain.lobby.LobbyId;
import be.kdg.ip.platform_service_backend.game.domain.lobby.LobbyRepository;
import be.kdg.ip.platform_service_backend.game.infrastructure.game.jpa.JpaGameEntity;
import be.kdg.ip.platform_service_backend.game.infrastructure.game.jpa.JpaGameRepository;
import be.kdg.ip.platform_service_backend.game.infrastructure.lobby.jpa.JpaLobbyEntity;
import be.kdg.ip.platform_service_backend.game.infrastructure.lobby.jpa.JpaLobbyRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class DbLobbyRepository implements LobbyRepository {

    private final JpaLobbyRepository jpaLobbyRepository;
    private final JpaGameRepository jpaGameRepository;

    public DbLobbyRepository(JpaLobbyRepository jpaLobbyRepository, JpaGameRepository jpaGameRepository) {
        this.jpaLobbyRepository = jpaLobbyRepository;
        this.jpaGameRepository = jpaGameRepository;
    }

    @Override
    public void save(Lobby lobby) {
        GameId gameId = lobby.getGame().getId();
        JpaGameEntity gameEntity = jpaGameRepository.findById(gameId.id())
                .orElseThrow(gameId::notFound);
        JpaLobbyEntity jpaLobbyEntity = JpaLobbyEntity.fromDomain(lobby, gameEntity);
        jpaLobbyRepository.save(jpaLobbyEntity);
    }

    @Override
    public Optional<Lobby> findById(LobbyId lobbyId) {
        return jpaLobbyRepository.findById(lobbyId.id())
                .map(JpaLobbyEntity::toDomain);
    }
}
