package cl.duoc.pedidos360.consumer.messaging;

import com.rabbitmq.client.Channel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Consumidor dedicado a registrar en logs los mensajes no entregados que llegan a las Dead Letter Queues.
 */
@Slf4j
@Component
public class DeadLetterQueueConsumer {

    @RabbitListener(
            queues = {
                    "${app.rabbit.dead-letter-queues.notifications}",
                    "${app.rabbit.dead-letter-queues.tickets}",
                    "${app.rabbit.dead-letter-queues.documents}"
            },
            containerFactory = "dlqListenerContainerFactory"
    )
    public void onDeadLetterMessage(Message message, Channel channel) throws IOException {
        MessageProperties props = message.getMessageProperties();
        long deliveryTag = props.getDeliveryTag();
        String queue = props.getConsumerQueue();
        Object retryCount = props.getHeaders().get("x-retry-count");
        Object xDeath = props.getHeaders().get("x-death");
        String payload = new String(message.getBody(), StandardCharsets.UTF_8);

        log.error("[DLQ ALERTA] Mensaje no entregado registrado desde '{}'. Reintentos: {}, x-death: {}, Payload: {}",
                queue, retryCount, xDeath, payload);

        channel.basicAck(deliveryTag, false);
    }
}
