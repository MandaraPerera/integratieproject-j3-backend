package be.kdg.ip.platform_service_backend.user;

import be.kdg.ip.platform_service_backend.shared.domain.GameId;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import be.kdg.ip.platform_service_backend.shared.dto.PurchasePlayerDto;

public interface UserContext {
    void addGameToPlayer(PlayerId playerId, GameId gameId);

    PurchasePlayerDto getCountryAndBirthdate(PlayerId playerId);

    boolean isNotPurchasedByPlayer(GameId gameId, PlayerId playerId);
}
