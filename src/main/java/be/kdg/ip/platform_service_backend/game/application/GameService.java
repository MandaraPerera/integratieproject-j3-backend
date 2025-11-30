package be.kdg.ip.platform_service_backend.game.application;

import be.kdg.ip.platform_service_backend.game.domain.Game;
import be.kdg.ip.platform_service_backend.game.domain.repository.GameRepository;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class GameService {
    private final GameRepository dbGame;

    public GameService(@Qualifier("dbGameRepository") final GameRepository dbGame) {
        this.dbGame = dbGame;
    }

    public List<Game> findAllGames() {
        return dbGame.findAllGames();
    }

    public List<Game> findActiveGames() {
        return dbGame.findActiveGames();
    }
}
