package be.kdg.ip.platform_service_backend.game.infrastructure.messaging;

import org.springframework.amqp.core.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GameRabbitMQTopology {

    @Value("${rabbit.game.platform.exchange}")
    private String gameEventsExchange;

    @Value("${rabbit.game.platform.registered.queue}")
    private String registeredQueue;

    @Value("${rabbit.game.platform.registered.binding}")
    private String registeredBinding;

    @Value("${rabbit.game.platform.ended.queue}")
    private String endedQueue;

    @Value("${rabbit.game.platform.ended.binding}")
    private String endedBinding;

    @Bean
    public TopicExchange gameEventsExchange() {
        return new TopicExchange(gameEventsExchange, true, false);
    }

    @Bean
    public Queue registeredQueue() {
        return QueueBuilder.durable(registeredQueue).build();
    }

    @Bean
    public Queue endedQueue() {
        return QueueBuilder.durable(endedQueue).build();
    }

    @Bean
    public Binding registeredBinding(TopicExchange gameEventsExchange, Queue registeredQueue) {
        return BindingBuilder
                .bind(registeredQueue)
                .to(gameEventsExchange)
                .with(registeredBinding);
    }

    @Bean
    public Binding endedBinding(TopicExchange gameEventsExchange, Queue endedQueue) {
        return BindingBuilder
                .bind(endedQueue)
                .to(gameEventsExchange)
                .with(endedBinding);
    }
}
