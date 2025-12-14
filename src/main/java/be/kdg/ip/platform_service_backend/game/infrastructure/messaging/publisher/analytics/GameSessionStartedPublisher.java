package be.kdg.ip.platform_service_backend.game.infrastructure.messaging.publisher.analytics;

import be.kdg.ip.platform_service_backend.game.infrastructure.messaging.event.analytics.GameSessionStartedEvent;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class GameSessionStartedPublisher {
    private final RabbitTemplate rabbitTemplate;


    @Value("platform.analytics")
    private String platformAnalyticsExchange;
    @Value("platform.event.game_session_started")
    private String sessionStartedRoutingKey;


    public GameSessionStartedPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }


    public void publishGameSessionStartedEvent(GameSessionStartedEvent event) {
        rabbitTemplate.convertAndSend(
                platformAnalyticsExchange,
                sessionStartedRoutingKey,
                event
        );
    }
}

