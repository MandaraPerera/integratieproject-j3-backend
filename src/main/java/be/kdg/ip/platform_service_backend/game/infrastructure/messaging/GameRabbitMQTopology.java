package be.kdg.ip.platform_service_backend.game.infrastructure.messaging;

import org.springframework.amqp.core.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GameRabbitMQTopology {

    @Value("${rabbit.game.platform.exchange}")
    private String gameEventsExchangeName;

    @Value("${rabbit.game.platform.queue}")
    private String gameEventsQueueName;

    @Value("${rabbit.game.platform.binding}")
    private String gameEventsBindingKey;

    @Bean
    public TopicExchange gameEventsExchange() {
        return new TopicExchange(gameEventsExchangeName, true, false);
    }

    @Bean
    public Queue gameEventsQueue() {
        return QueueBuilder.durable(gameEventsQueueName).build();
    }

    @Bean
    public Binding gameEventsBinding(TopicExchange gameEventsExchange, Queue gameEventsQueue) {
        return BindingBuilder
                .bind(gameEventsQueue)
                .to(gameEventsExchange)
                .with(gameEventsBindingKey); // game.*.registered
    }
}
