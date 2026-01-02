package be.kdg.ip.platform_service_backend.game.domain.lobby;

import be.kdg.ip.platform_service_backend.game.domain.session.GameSessionId;
import be.kdg.ip.platform_service_backend.shared.domain.GameId;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import org.jmolecules.ddd.annotation.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LobbyRepository {
    void save(Lobby lobby);

    Optional<Lobby> findById(LobbyId lobbyId);

    List<Lobby> findJoinableLobbiesForGame(GameId gameId);

    boolean isPlayerInActiveLobby(PlayerId playerId);

    Optional<Lobby> findByGameSessionId(GameSessionId gameSessionId);

    LobbyId findActiveLobbyForPlayer(PlayerId playerId);
}
