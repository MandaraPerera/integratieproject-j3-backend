package be.kdg.ip.platform_service_backend.game.application;

import be.kdg.ip.platform_service_backend.game.domain.game.Game;
import be.kdg.ip.platform_service_backend.game.domain.game.GameId;
import be.kdg.ip.platform_service_backend.game.domain.game.GameRepository;
import be.kdg.ip.platform_service_backend.game.infrastructure.messaging.event.GameRegisteredEvent;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class GameService {

    private final GameRepository gameRepository;

    public GameService(GameRepository gameRepository) {
        this.gameRepository = gameRepository;
    }

    public Game findById(GameId gameId) {
        return gameRepository.findById(gameId).orElseThrow(gameId::notFound);
    }

    public List<Game> findActiveGames() {
        return gameRepository.findActiveGames();
    }

    public void register(GameRegisteredEvent event) {
        gameRepository.save(GameRegisteredEvent.to(event));
    }
}
