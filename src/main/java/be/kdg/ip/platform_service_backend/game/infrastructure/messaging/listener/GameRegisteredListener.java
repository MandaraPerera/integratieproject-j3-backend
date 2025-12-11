package be.kdg.ip.platform_service_backend.game.infrastructure.messaging.listener;

import be.kdg.ip.platform_service_backend.game.application.GameService;
import be.kdg.ip.platform_service_backend.game.infrastructure.messaging.event.GameRegisteredEvent;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class GameRegisteredListener {

    private final GameService gameService;

    public GameRegisteredListener(GameService gameService) {
        this.gameService = gameService;
    }

    @RabbitListener(queues = "${rabbit.game.platform.registered.queue}")
    public void onGameRegistered(GameRegisteredEvent event) {
        gameService.register(event);
    }
}
