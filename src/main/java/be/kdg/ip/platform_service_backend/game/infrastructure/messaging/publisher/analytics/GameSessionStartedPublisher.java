package be.kdg.ip.platform_service_backend.game.infrastructure.messaging.publisher.analytics;

import be.kdg.ip.platform_service_backend.game.infrastructure.messaging.event.analytics.GameSessionStartedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class GameSessionStartedPublisher {
    private final RabbitTemplate rabbitTemplate;

    @Value("${rabbit.platform.analytics.exchange}")
    private String platformAnalyticsExchange;

    @Value("${rabbit.platform.analytics.routingkey.started}")
    private String sessionStartedRoutingKey;

    public GameSessionStartedPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishGameSessionStartedEvent(GameSessionStartedEvent event) {
        try {
            rabbitTemplate.convertAndSend(platformAnalyticsExchange, sessionStartedRoutingKey, event);
        } catch (AmqpException e) {
            log.warn(
                    "Analytics publish failed; continuing without analytics. routingKey={}",
                    sessionStartedRoutingKey,
                    e
            );
        }
    }
}

