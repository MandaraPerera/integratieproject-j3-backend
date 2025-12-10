package be.kdg.ip.platform_service_backend.game.application;

import be.kdg.ip.platform_service_backend.game.domain.game.Game;
import be.kdg.ip.platform_service_backend.game.domain.game.GameId;
import be.kdg.ip.platform_service_backend.game.domain.game.exceptions.GameNotActiveException;
import be.kdg.ip.platform_service_backend.game.domain.lobby.Lobby;
import be.kdg.ip.platform_service_backend.game.domain.lobby.LobbyId;
import be.kdg.ip.platform_service_backend.game.domain.lobby.LobbyRepository;
import be.kdg.ip.platform_service_backend.game.domain.lobby.exception.*;
import be.kdg.ip.platform_service_backend.game.domain.session.exception.NotEnoughPlayersException;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class LobbyService {

    private final LobbyRepository lobbyRepository;
    private final GameService gameService;

    public LobbyService(LobbyRepository lobbyRepository, GameService gameService) {
        this.lobbyRepository = lobbyRepository;
        this.gameService = gameService;
    }

    public Lobby findById(LobbyId lobbyId, PlayerId playerId) {
        Lobby lobby = lobbyRepository.findById(lobbyId).orElseThrow(lobbyId::notFound);
        if (!lobby.isPlayerInLobby(playerId)) throw new PlayerIsNotInLobbyException();
        return lobby;
    }

    public Lobby create(GameId gameId, PlayerId playerId, String username) {
        if (lobbyRepository.isPlayerInActiveLobby(playerId)) throw new PlayerAlreadyInActiveLobbyException();
        Game game = gameService.findById(gameId);
        if (!game.isActive()) throw new GameNotActiveException();
        Lobby lobby = Lobby.create(game);
        lobby.addHost(playerId, username);
        lobbyRepository.save(lobby);
        return lobby;
    }

    public Lobby join(LobbyId lobbyId, PlayerId playerId, String username) {
        if (lobbyRepository.isPlayerInActiveLobby(playerId)) throw new PlayerAlreadyInActiveLobbyException();
        Lobby lobby = lobbyRepository.findById(lobbyId).orElseThrow(lobbyId::notFound);
        if (lobby.isPlayerInLobby(playerId)) throw new PlayerInLobbyException();
        if (lobby.isSessionInProgress()) throw new LobbyInProgressException();
        if (lobby.isLobbyEnded()) throw new LobbyEndedException();
        lobby.addPlayer(playerId, username);
        lobbyRepository.save(lobby);
        return lobby;
    }

    public Lobby leave(LobbyId lobbyId, PlayerId playerId) {
        Lobby lobby = lobbyRepository.findById(lobbyId).orElseThrow(lobbyId::notFound);
        if (lobby.isSessionInProgress()) throw new LobbyInProgressException();
        if (lobby.isLobbyEnded()) throw new LobbyEndedException();
        if (!lobby.isPlayerInLobby(playerId)) throw new PlayerIsNotInLobbyException();
        lobby.removePlayer(playerId);
        lobbyRepository.save(lobby);
        return lobby;
    }

    public Lobby startSession(LobbyId lobbyId, PlayerId playerId) {
        Lobby lobby = lobbyRepository.findById(lobbyId).orElseThrow(lobbyId::notFound);
        if (lobby.isNotHost(playerId)) throw new PlayerIsNotHostException();
        if (!lobby.isEnoughPlayersInLobby()) throw new NotEnoughPlayersException();
        lobby.startSession();
        lobbyRepository.save(lobby);
        return lobby;
    }

    public Lobby openMatchmaking(LobbyId lobbyId, PlayerId playerId) {
        Lobby lobby = lobbyRepository.findById(lobbyId).orElseThrow(lobbyId::notFound);
        if (lobby.isNotHost(playerId)) throw new PlayerIsNotHostException();
        lobby.openMatchmaking();
        lobbyRepository.save(lobby);
        return lobby;
    }

    public Lobby closeMatchmaking(LobbyId lobbyId, PlayerId playerId) {
        Lobby lobby = lobbyRepository.findById(lobbyId).orElseThrow(lobbyId::notFound);
        if (lobby.isNotHost(playerId)) throw new PlayerIsNotHostException();
        lobby.closeMatchmaking();
        lobbyRepository.save(lobby);
        return lobby;
    }

    public List<Lobby> findJoinableLobbiesForGame(GameId gameId) {
        return lobbyRepository.findJoinableLobbiesForGame(gameId);
    }
}
