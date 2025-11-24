package be.kdg.ip.platform_service_backend.games.application;

import be.kdg.ip.platform_service_backend.games.domain.Game;
import be.kdg.ip.platform_service_backend.games.domain.repository.GameRepository;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Collection;

@Service
public class GameService {
    private final GameRepository dbGame;

    public GameService(
            @Qualifier("dbGameRepository") final GameRepository dbGame) {
        this.dbGame = dbGame;
    }

    public Collection<Game> findAllGames() {
        return dbGame.findAllGames();
    }

}
