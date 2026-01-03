package be.kdg.ip.platform_service_backend.game.application;

import be.kdg.ip.platform_service_backend.game.GameContext;
import be.kdg.ip.platform_service_backend.game.domain.game.Game;
import be.kdg.ip.platform_service_backend.game.domain.game.GameRepository;
import be.kdg.ip.platform_service_backend.game.domain.session.GameSessionRepository;
import be.kdg.ip.platform_service_backend.shared.domain.GameId;
import be.kdg.ip.platform_service_backend.shared.domain.Money;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import be.kdg.ip.platform_service_backend.shared.dto.PurchaseGameDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GameContextImpl implements GameContext {

    private final GameRepository gameRepository;
    private final GameSessionRepository gameSessionRepository;

    public GameContextImpl(GameRepository gameRepository, GameSessionRepository gameSessionRepository) {
        this.gameRepository = gameRepository;
        this.gameSessionRepository = gameSessionRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Money getGamePrice(GameId gameId) {
        Game game = gameRepository.findById(gameId).orElseThrow(gameId::notFound);
        return game.getPrice();
    }

    @Override
    public PurchaseGameDto getNameAndCategory(GameId gameId) {
        Game game = gameRepository.findById(gameId).orElseThrow(gameId::notFound);
        return new PurchaseGameDto(game.getName(), game.getCategory());
    }

    @Override
    public long getGamesPlayedByPlayer(PlayerId playerId) {
        return gameSessionRepository.countSessionsPlayedByPlayer(playerId);
    }

    @Override
    public long getGamesWonByPlayer(PlayerId playerId) {
        return gameSessionRepository.countSessionsWonByPlayer(playerId);
    }

    @Override
    public long getGamesDrawnByPlayer(PlayerId playerId) {
        return gameSessionRepository.countSessionsDrawnByPlayer(playerId);
    }
}
