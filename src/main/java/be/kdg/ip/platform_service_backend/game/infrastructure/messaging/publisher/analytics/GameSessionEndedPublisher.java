package be.kdg.ip.platform_service_backend.game.infrastructure.messaging.publisher.analytics;

import be.kdg.ip.platform_service_backend.game.infrastructure.messaging.event.analytics.GameSessionEndEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class GameSessionEndedPublisher {
    private final RabbitTemplate rabbitTemplate;

    @Value("${rabbit.platform.analytics.exchange}")
    private String platformAnalyticsExchange;

    @Value("${rabbit.platform.analytics.routingkey.ended}")
    private String sessionEndedRoutingKey;

    public GameSessionEndedPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishGameSessionEndedEvent(GameSessionEndEvent event) {
        try {
            rabbitTemplate.convertAndSend(platformAnalyticsExchange, sessionEndedRoutingKey, event);
        } catch (AmqpException e) {
            log.warn(
                    "Analytics publish failed; continuing without analytics. routingKey={}",
                    sessionEndedRoutingKey,
                    e
            );
        }
    }
}



