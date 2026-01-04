package be.kdg.ip.platform_service_backend.game.infrastructure.persistence.lobby;

import be.kdg.ip.platform_service_backend.game.domain.lobby.Lobby;
import be.kdg.ip.platform_service_backend.game.domain.lobby.LobbyId;
import be.kdg.ip.platform_service_backend.game.domain.lobby.LobbyRepository;
import be.kdg.ip.platform_service_backend.game.domain.lobby.LobbyStatus;
import be.kdg.ip.platform_service_backend.game.domain.session.GameSessionId;
import be.kdg.ip.platform_service_backend.game.infrastructure.persistence.game.jpa.JpaGameEntity;
import be.kdg.ip.platform_service_backend.game.infrastructure.persistence.game.jpa.JpaGameRepository;
import be.kdg.ip.platform_service_backend.game.infrastructure.persistence.lobby.jpa.JpaLobbyEntity;
import be.kdg.ip.platform_service_backend.game.infrastructure.persistence.lobby.jpa.JpaLobbyRepository;
import be.kdg.ip.platform_service_backend.shared.domain.GameId;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import org.springframework.stereotype.Repository;

import java.util.List;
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

    @Override
    public List<Lobby> findJoinableLobbiesForGame(GameId gameId) {
        return jpaLobbyRepository.findAllByIsMatchmakingOpenTrueAndStatusAndGame_Id(LobbyStatus.IN_LOBBY, gameId.id())
                .stream().map(JpaLobbyEntity::toDomain).toList();
    }

    @Override
    public boolean isPlayerInActiveLobby(PlayerId playerId) {
        return jpaLobbyRepository.existsByLobbyPlayers_PlayerIdAndStatusNot(playerId.id(), LobbyStatus.ENDED);
    }

    @Override
    public Optional<Lobby> findByGameSessionId(GameSessionId gameSessionId) {
        JpaLobbyEntity jpaLobbyEntity = jpaLobbyRepository.findByGameSessions_Id(gameSessionId.id())
                .orElseThrow(gameSessionId::notFound);
        return Optional.of(jpaLobbyEntity.toDomain());
    }

    @Override
    public LobbyId findActiveLobbyForPlayer(PlayerId playerId) {
        return jpaLobbyRepository
                .findByLobbyPlayers_PlayerIdAndStatusNot(playerId.id(), LobbyStatus.ENDED)
                .map(e -> new LobbyId(e.getId()))
                .orElse(null);
    }
}
