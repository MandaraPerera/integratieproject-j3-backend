package be.kdg.ip.platform_service_backend.game.application;

import be.kdg.ip.platform_service_backend.game.domain.game.Game;
import be.kdg.ip.platform_service_backend.game.domain.game.exceptions.GameNotActiveException;
import be.kdg.ip.platform_service_backend.game.domain.game.exceptions.GameNotPurchasedException;
import be.kdg.ip.platform_service_backend.game.domain.lobby.Lobby;
import be.kdg.ip.platform_service_backend.game.domain.lobby.LobbyId;
import be.kdg.ip.platform_service_backend.game.domain.lobby.LobbyRepository;
import be.kdg.ip.platform_service_backend.game.domain.lobby.exception.*;
import be.kdg.ip.platform_service_backend.game.domain.session.GameSession;
import be.kdg.ip.platform_service_backend.game.domain.session.GameSessionId;
import be.kdg.ip.platform_service_backend.game.infrastructure.messaging.event.GameSessionEndedEvent;
import be.kdg.ip.platform_service_backend.game.infrastructure.messaging.event.StartGameSessionEvent;
import be.kdg.ip.platform_service_backend.game.infrastructure.messaging.event.analytics.GameSessionEndEvent;
import be.kdg.ip.platform_service_backend.game.infrastructure.messaging.event.analytics.GameSessionStartedEvent;
import be.kdg.ip.platform_service_backend.game.infrastructure.messaging.publisher.StartGameSessionPublisher;
import be.kdg.ip.platform_service_backend.game.infrastructure.messaging.publisher.analytics.GameSessionEndedPublisher;
import be.kdg.ip.platform_service_backend.game.infrastructure.messaging.publisher.analytics.GameSessionStartedPublisher;
import be.kdg.ip.platform_service_backend.shared.domain.GameId;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import be.kdg.ip.platform_service_backend.user.UserContext;
import be.kdg.ip.platform_service_backend.user.application.PlayerService;
import be.kdg.ip.platform_service_backend.user.domain.player.Player;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class LobbyService {

    private final LobbyRepository lobbyRepository;
    private final GameService gameService;
    private final PlayerService playerService;
    private final UserContext userContext;
    private final StartGameSessionPublisher startGameSessionPublisher;
    private final GameSessionStartedPublisher gameSessionStartedPublisher;
    private final GameSessionEndedPublisher gameSessionEndedPublisher;

    public LobbyService(LobbyRepository lobbyRepository, GameService gameService, PlayerService playerService, UserContext userContext, StartGameSessionPublisher startGameSessionPublisher, GameSessionStartedPublisher gameSessionStartedPublisher, GameSessionEndedPublisher gameSessionEndedPublisher) {
        this.lobbyRepository = lobbyRepository;
        this.gameService = gameService;
        this.playerService = playerService;
        this.userContext = userContext;
        this.startGameSessionPublisher = startGameSessionPublisher;
        this.gameSessionStartedPublisher = gameSessionStartedPublisher;
        this.gameSessionEndedPublisher = gameSessionEndedPublisher;
    }

    public Lobby findById(LobbyId lobbyId, PlayerId playerId) {
        Lobby lobby = lobbyRepository.findById(lobbyId).orElseThrow(lobbyId::notFound);
        if (!lobby.isPlayerInLobby(playerId)) throw new PlayerIsNotInLobbyException();
        return lobby;
    }

    public Lobby create(GameId gameId, PlayerId playerId, String username) {
        if (userContext.isNotPurchasedByPlayer(gameId, playerId)) throw new GameNotPurchasedException();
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
        if (userContext.isNotPurchasedByPlayer(lobby.getGame().getId(), playerId)) throw new GameNotPurchasedException();
        if (lobby.isPlayerInLobby(playerId)) throw new PlayerInLobbyException();
        if (!lobby.isMatchmakingOpen()) throw new MatchmakingClosedException();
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

    public Lobby startGameSession(LobbyId lobbyId, PlayerId playerId) {
        Lobby lobby = lobbyRepository.findById(lobbyId).orElseThrow(lobbyId::notFound);
        if (lobby.isNotHost(playerId)) throw new PlayerIsNotHostException();
        GameSession session = lobby.startSession();
        lobbyRepository.save(lobby);
        Player player = playerService.findById(playerId);
        gameSessionStartedPublisher.publishGameSessionStartedEvent(GameSessionStartedEvent.from(session, player, lobby));
        switch (lobby.getGame().getName()) {
            case "Tic Tac Toe" -> startGameSessionPublisher.publishStartTicTacToe(StartGameSessionEvent.from(session));
            case "Blokus" -> startGameSessionPublisher.publishStartBlokus(StartGameSessionEvent.from(session));
        }
        return lobby;
    }

    public void endGameSession(GameSessionEndedEvent event) {
        GameSessionId gameSessionId = new GameSessionId(event.sessionId());
        String winner = event.draw() ? null : event.winner();
        Lobby lobby = lobbyRepository.findByGameSessionId(gameSessionId).orElseThrow(gameSessionId::notFound);
        lobby.endSession(winner);
        lobbyRepository.save(lobby);
        Player host = playerService.findById(lobby.getHost().getPlayerId());
        gameSessionEndedPublisher.publishGameSessionEndedEvent(GameSessionEndEvent.from(lobby.getGameSessions().getLast(), host, lobby.getGame()));
    }

    public LobbyId getLobbyIdByGameSessionId(GameSessionId gameSessionId) {
        return lobbyRepository.findByGameSessionId(gameSessionId).map(Lobby::getId).orElseThrow(gameSessionId::notFound);
    }

    public LobbyId findActiveLobby(PlayerId playerId) {
        return lobbyRepository.findActiveLobbyForPlayer(playerId);
    }
}
