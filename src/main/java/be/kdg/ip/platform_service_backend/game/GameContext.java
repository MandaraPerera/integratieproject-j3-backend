package be.kdg.ip.platform_service_backend.game;

import be.kdg.ip.platform_service_backend.game.api.dto.GameDto;
import be.kdg.ip.platform_service_backend.shared.domain.GameId;
import be.kdg.ip.platform_service_backend.shared.domain.Money;

public interface GameContext {
    Money getGamePrice(GameId gameId);
    GameDto getGame(GameId gameId);
}
