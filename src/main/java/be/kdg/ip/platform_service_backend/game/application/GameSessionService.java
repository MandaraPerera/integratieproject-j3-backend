package be.kdg.ip.platform_service_backend.game.application;

import be.kdg.ip.platform_service_backend.game.domain.lobby.LobbyId;
import be.kdg.ip.platform_service_backend.game.domain.lobby.exception.PlayerIsNotInLobbyException;
import be.kdg.ip.platform_service_backend.game.domain.session.GameSession;
import be.kdg.ip.platform_service_backend.game.domain.session.GameSessionId;
import be.kdg.ip.platform_service_backend.game.domain.session.GameSessionRepository;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class GameSessionService {

    private final GameSessionRepository gameSessionRepository;
    private final LobbyService lobbyService;

    public GameSessionService(GameSessionRepository gameSessionRepository, LobbyService lobbyService) {
        this.gameSessionRepository = gameSessionRepository;
        this.lobbyService = lobbyService;
    }

    public GameSession getGameSession(GameSessionId gameSessionId, PlayerId playerId) {
        GameSession gameSession = gameSessionRepository.findById(gameSessionId).orElseThrow(gameSessionId::notFound);
        if (!gameSession.hasPlayer(playerId)) throw new PlayerIsNotInLobbyException();
        return gameSession;
    }

    public LobbyId getLobbyId(GameSessionId gameSessionId) {
        return lobbyService.getLobbyIdByGameSessionId(gameSessionId);
    }
}
