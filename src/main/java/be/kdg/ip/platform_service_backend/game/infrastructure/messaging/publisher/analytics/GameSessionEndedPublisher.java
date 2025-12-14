package be.kdg.ip.platform_service_backend.game.infrastructure.messaging.publisher.analytics;

import be.kdg.ip.platform_service_backend.game.infrastructure.messaging.event.analytics.GameSessionEndedEvent;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class GameSessionEndedPublisher {
    private final RabbitTemplate rabbitTemplate;


    @Value("platform.analytics")
    private String platformAnalyticsExchange;
    @Value("platform.event.game_session_ended")
    private String sessionEndedRoutingKey;


    public GameSessionEndedPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }


    public void publishGameSessionEndedEvent(GameSessionEndedEvent event) {
        rabbitTemplate.convertAndSend(
                platformAnalyticsExchange,
                sessionEndedRoutingKey,
                event
        );
    }
}



