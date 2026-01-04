package be.kdg.ip.platform_service_backend.shop.infrastructure.messaging.analytics.publisher;

import be.kdg.ip.platform_service_backend.shop.infrastructure.messaging.analytics.event.PurchaseMadeEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class PurchaseMadePublisher {
    private final RabbitTemplate rabbitTemplate;

    @Value("${rabbit.platform.analytics.exchange}")
    private String platformAnalyticsExchange;

    @Value("${rabbit.platform.analytics.routingkey.purchase}")
    private String purchaseMadeRoutingKey;

    public PurchaseMadePublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishPurchaseMadeEvent(PurchaseMadeEvent event) {
        try {
            rabbitTemplate.convertAndSend(platformAnalyticsExchange, purchaseMadeRoutingKey, event);
        } catch (AmqpException e) {
            log.warn(
                    "Analytics publish failed; continuing without analytics. routingKey={}",
                    purchaseMadeRoutingKey,
                    e
            );
        }
    }
}
