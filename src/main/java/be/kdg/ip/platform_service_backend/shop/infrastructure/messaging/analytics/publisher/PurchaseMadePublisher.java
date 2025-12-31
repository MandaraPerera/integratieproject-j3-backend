package be.kdg.ip.platform_service_backend.shop.infrastructure.messaging.analytics.publisher;

import be.kdg.ip.platform_service_backend.game.infrastructure.messaging.event.analytics.GameSessionEndEvent;
import be.kdg.ip.platform_service_backend.shop.infrastructure.messaging.analytics.event.PurchaseMadeEvent;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class PurchaseMadePublisher {
    private final RabbitTemplate rabbitTemplate;

    @Value("platform.analytics")
    private String platformAnalyticsExchange;

    @Value("platform.event.game_session_ended")
    private String sessionEndedRoutingKey;

    public PurchaseMadePublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishPurchaseMaseEvent(PurchaseMadeEvent event) {
        rabbitTemplate.convertAndSend(
                platformAnalyticsExchange,
                sessionEndedRoutingKey,
                event
        );
    }}
