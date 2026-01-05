package be.kdg.ip.platform_service_backend.game.application;

import be.kdg.ip.platform_service_backend.game.domain.game.Game;
import be.kdg.ip.platform_service_backend.game.domain.game.GameRepository;
import be.kdg.ip.platform_service_backend.game.infrastructure.messaging.event.GameRegisteredEvent;
import be.kdg.ip.platform_service_backend.shared.domain.GameId;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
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

    public List<Game> findGames() {
        return gameRepository.findAll();
    }

    public void register(GameRegisteredEvent event) {
        if (gameRepository.existsByUrl(event.url())) {
            log.warn("Game with url {} already exists. Dismissing registered event.", event.url());
            return;
        }
        gameRepository.save(GameRegisteredEvent.to(event));
    }
}
