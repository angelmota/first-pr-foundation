package org.firstprfoundation;

import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;
import com.rabbitmq.client.GetResponse;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.RabbitMQContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifies dead-letter routing for the {@code fpr.events} topology using a real RabbitMQ broker.
 *
 * <p>Scoped to this class only (not the full API suite) so {@code mvn verify} stays fast on machines
 * without Docker; GitHub Actions runners include Docker, so CI still exercises the topology.
 */
@Testcontainers
class RabbitDlqTopologyTest {

    private static final String EXCHANGE = "fpr.events";
    private static final String DLX = "fpr.dlx";
    private static final String DLQ = "fpr.dlq";
    private static final String AUDIT_QUEUE = "fpr.audit";

    @Container
    static RabbitMQContainer rabbit = new RabbitMQContainer("rabbitmq:3.13-management");

    @Test
    void rejectedConsumerMessageRoutesToDeadLetterQueue() throws Exception {
        ConnectionFactory factory = new ConnectionFactory();
        factory.setHost(rabbit.getHost());
        factory.setPort(rabbit.getAmqpPort());
        factory.setUsername(rabbit.getAdminUsername());
        factory.setPassword(rabbit.getAdminPassword());

        try (Connection connection = factory.newConnection();
                Channel channel = connection.createChannel()) {
            channel.exchangeDeclare(EXCHANGE, "topic", true);
            channel.exchangeDeclare(DLX, "direct", true);
            channel.queueDeclare(DLQ, true, false, false, null);
            channel.queueBind(DLQ, DLX, DLQ);

            Map<String, Object> args = new HashMap<>();
            args.put("x-dead-letter-exchange", DLX);
            args.put("x-dead-letter-routing-key", DLQ);
            channel.queueDeclare(AUDIT_QUEUE, true, false, false, args);
            channel.queueBind(AUDIT_QUEUE, EXCHANGE, "content.#");

            CountDownLatch consumed = new CountDownLatch(1);
            channel.basicConsume(
                    AUDIT_QUEUE,
                    false,
                    (consumerTag, delivery) -> {
                        channel.basicNack(delivery.getEnvelope().getDeliveryTag(), false, false);
                        consumed.countDown();
                    },
                    consumerTag -> {});

            byte[] body = "{\"eventId\":\"test\"}".getBytes(StandardCharsets.UTF_8);
            channel.basicPublish(EXCHANGE, "content.program.published", null, body);

            assertThat(consumed.await(5, TimeUnit.SECONDS)).isTrue();

            GetResponse deadLetter = null;
            for (int attempt = 0; attempt < 20 && deadLetter == null; attempt++) {
                deadLetter = channel.basicGet(DLQ, true);
                if (deadLetter == null) {
                    Thread.sleep(100);
                }
            }

            assertThat(deadLetter).isNotNull();
            assertThat(new String(deadLetter.getBody(), StandardCharsets.UTF_8)).contains("eventId");
        }
    }
}
