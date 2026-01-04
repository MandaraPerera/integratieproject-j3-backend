package be.kdg.ip.platform_service_backend.game;

import be.kdg.ip.platform_service_backend.shared.domain.GameId;
import be.kdg.ip.platform_service_backend.shared.domain.Money;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import be.kdg.ip.platform_service_backend.shared.dto.PurchaseGameDto;

public interface GameContext {
    Money getGamePrice(GameId gameId);

    PurchaseGameDto getNameAndCategory(GameId gameId);

    long getGamesPlayedByPlayer(PlayerId playerId);

    long getGamesWonByPlayer(PlayerId playerId);

    long getGamesDrawnByPlayer(PlayerId playerId);
}
