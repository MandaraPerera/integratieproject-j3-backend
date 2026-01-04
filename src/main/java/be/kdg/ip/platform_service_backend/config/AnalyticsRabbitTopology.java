package be.kdg.ip.platform_service_backend.config;

import org.springframework.amqp.core.*;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AnalyticsRabbitTopology {

    @Value("${rabbit.platform.analytics.exchange}")
    private String exchange;

    @Value("${rabbit.platform.analytics.queue}")
    private String queue;

    @Value("${rabbit.platform.analytics.routingkey.all}")
    private String routingKey;

    @Bean
    public TopicExchange analyticsExchange() {
        return new TopicExchange(exchange, true, false);
    }

    @Bean
    public Queue analyticsQueue() {
        return QueueBuilder.durable(queue).build();
    }

    @Bean
    public Binding analyticsBinding(Queue analyticsQueue, TopicExchange analyticsExchange) {
        return BindingBuilder.bind(analyticsQueue).to(analyticsExchange).with(routingKey);
    }
}
