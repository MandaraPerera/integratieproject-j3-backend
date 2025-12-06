package be.kdg.ip.platform_service_backend.game.application;

import be.kdg.ip.platform_service_backend.game.domain.game.Game;
import be.kdg.ip.platform_service_backend.game.domain.game.GameId;
import be.kdg.ip.platform_service_backend.game.domain.lobby.Lobby;
import be.kdg.ip.platform_service_backend.game.domain.lobby.LobbyId;
import be.kdg.ip.platform_service_backend.game.domain.lobby.LobbyRepository;
import be.kdg.ip.platform_service_backend.game.exception.GameNotActiveException;
import be.kdg.ip.platform_service_backend.game.exception.PlayerIsNotHostException;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class LobbyService {

    private final LobbyRepository lobbyRepository;
    private final GameService gameService;

    public LobbyService(LobbyRepository lobbyRepository, GameService gameService) {
        this.lobbyRepository = lobbyRepository;
        this.gameService = gameService;
    }

    public Lobby start(GameId gameId, PlayerId playerId) {
        Game game = gameService.findById(gameId);
        if (!game.isActive()) throw new GameNotActiveException("Game is not active");
        Lobby lobby = Lobby.create(game);
        lobby.addHost(playerId);
        lobbyRepository.save(lobby);
        return lobby;
    }

    public Lobby openMatchmaking(LobbyId lobbyId, PlayerId playerId) {
        Lobby lobby = lobbyRepository.findById(lobbyId).orElseThrow(lobbyId::notFound);
        if (!lobby.isHost(playerId)) throw new PlayerIsNotHostException("Only the host can set matchmaking to open");
        lobby.openMatchmaking();
        lobbyRepository.save(lobby);
        return lobby;
    }

    public Lobby closeMatchmaking(LobbyId lobbyId, PlayerId playerId) {
        Lobby lobby = lobbyRepository.findById(lobbyId).orElseThrow(lobbyId::notFound);
        if (!lobby.isHost(playerId)) throw new PlayerIsNotHostException("Only the host can set matchmaking to closed");
        lobby.closeMatchmaking();
        lobbyRepository.save(lobby);
        return lobby;
    }
}
