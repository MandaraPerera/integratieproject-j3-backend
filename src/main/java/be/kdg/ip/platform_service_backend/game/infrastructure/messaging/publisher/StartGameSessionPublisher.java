package be.kdg.ip.platform_service_backend.game.infrastructure.messaging.publisher;

import be.kdg.ip.platform_service_backend.game.infrastructure.messaging.event.StartGameSessionEvent;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class StartGameSessionPublisher {

    private final RabbitTemplate rabbitTemplate;

    @Value("${rabbit.platform.game.exchange}")
    private String exchange;

    @Value("${rabbit.platform.game.routingkey.tictactoe.start-session}")
    private String tttRoutingKey;

    @Value("${rabbit.platform.game.routingkey.blokus.start-session}")
    private String blokusRoutingKey;

    public StartGameSessionPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishStartTicTacToe(StartGameSessionEvent event) {
        rabbitTemplate.convertAndSend(exchange, tttRoutingKey, event);
    }

    public void publishStartBlokus(StartGameSessionEvent event) {
        rabbitTemplate.convertAndSend(exchange, blokusRoutingKey, event);
    }
}
