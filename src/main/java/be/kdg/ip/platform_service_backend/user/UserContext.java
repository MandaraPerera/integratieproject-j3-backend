package be.kdg.ip.platform_service_backend.user;

import be.kdg.ip.platform_service_backend.shared.domain.GameId;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import be.kdg.ip.platform_service_backend.user.domain.player.Player;

public interface UserContext {
    void addGameToPlayer(PlayerId playerId, GameId gameId);

}
