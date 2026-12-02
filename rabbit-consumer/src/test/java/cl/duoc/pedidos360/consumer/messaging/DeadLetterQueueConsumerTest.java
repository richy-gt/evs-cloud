package cl.duoc.pedidos360.consumer.messaging;

import com.rabbitmq.client.Channel;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;

import java.nio.charset.StandardCharsets;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class DeadLetterQueueConsumerTest {

    @Test
    void logsAndAcknowledgesDeadLetterMessage() throws Exception {
        Channel channel = mock(Channel.class);
        DeadLetterQueueConsumer consumer = new DeadLetterQueueConsumer();

        MessageProperties properties = new MessageProperties();
        properties.setDeliveryTag(15L);
        properties.setConsumerQueue("pedidos.notifications.dlq");
        properties.setHeader("x-retry-count", 3);
        Message message = new Message("{\"id\":\"ped-001\"}".getBytes(StandardCharsets.UTF_8), properties);

        consumer.onDeadLetterMessage(message, channel);

        verify(channel).basicAck(15L, false);
    }
}
