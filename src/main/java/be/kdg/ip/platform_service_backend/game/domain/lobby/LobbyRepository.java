package be.kdg.ip.platform_service_backend.game.domain.lobby;

import org.jmolecules.ddd.annotation.Repository;

import java.util.Optional;

@Repository
public interface LobbyRepository {
    void save(Lobby lobby);

    Optional<Lobby> findById(LobbyId lobbyId);
}
