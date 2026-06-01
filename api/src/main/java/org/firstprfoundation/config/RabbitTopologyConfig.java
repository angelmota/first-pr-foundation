package org.firstprfoundation.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("!test")
@EnableConfigurationProperties(FprEventProperties.class)
public class RabbitTopologyConfig {

    @Bean
    TopicExchange fprEventsExchange(FprEventProperties properties) {
        return new TopicExchange(properties.exchange(), true, false);
    }

    @Bean
    DirectExchange deadLetterExchange(FprEventProperties properties) {
        return new DirectExchange(properties.deadLetterExchange(), true, false);
    }

    @Bean
    Queue deadLetterQueue(FprEventProperties properties) {
        return QueueBuilder.durable(properties.deadLetterQueue()).build();
    }

    @Bean
    Binding deadLetterBinding(
            Queue deadLetterQueue, DirectExchange deadLetterExchange, FprEventProperties properties) {
        return BindingBuilder.bind(deadLetterQueue)
                .to(deadLetterExchange)
                .with(properties.deadLetterQueue());
    }

    @Bean
    Queue auditQueue(FprEventProperties properties) {
        return consumerQueue(properties.auditQueue(), properties);
    }

    @Bean
    Queue notificationsQueue(FprEventProperties properties) {
        return consumerQueue(properties.notificationsQueue(), properties);
    }

    @Bean
    Queue revalidateQueue(FprEventProperties properties) {
        return consumerQueue(properties.revalidateQueue(), properties);
    }

    @Bean
    Binding auditBinding(Queue auditQueue, TopicExchange fprEventsExchange) {
        return BindingBuilder.bind(auditQueue).to(fprEventsExchange).with("content.#");
    }

    @Bean
    Binding notificationsBinding(Queue notificationsQueue, TopicExchange fprEventsExchange) {
        return BindingBuilder.bind(notificationsQueue).to(fprEventsExchange).with("content.*.published");
    }

    @Bean
    Binding revalidateBinding(Queue revalidateQueue, TopicExchange fprEventsExchange) {
        return BindingBuilder.bind(revalidateQueue).to(fprEventsExchange).with("content.*.published");
    }

    private static Queue consumerQueue(String name, FprEventProperties properties) {
        return QueueBuilder.durable(name)
                .deadLetterExchange(properties.deadLetterExchange())
                .deadLetterRoutingKey(properties.deadLetterQueue())
                .build();
    }
}
