package be.kdg.ip.platform_service_backend.game.domain.lobby;

import org.jmolecules.ddd.annotation.Repository;

@Repository
public interface LobbyRepository {
    void save(Lobby lobby);
}
