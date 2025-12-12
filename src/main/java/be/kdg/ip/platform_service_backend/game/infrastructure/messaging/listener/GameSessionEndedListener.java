package be.kdg.ip.platform_service_backend.game.infrastructure.messaging.listener;

import be.kdg.ip.platform_service_backend.game.application.LobbyService;
import be.kdg.ip.platform_service_backend.game.infrastructure.messaging.event.GameSessionEndedEvent;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class GameSessionEndedListener {

    private final LobbyService lobbyService;

    public GameSessionEndedListener(LobbyService lobbyService) {
        this.lobbyService = lobbyService;
    }

    @RabbitListener(queues = "${rabbit.game.platform.ended.queue}")
    public void onGameSessionEnded(GameSessionEndedEvent event) {
        lobbyService.endGameSession(event);
    }
}
