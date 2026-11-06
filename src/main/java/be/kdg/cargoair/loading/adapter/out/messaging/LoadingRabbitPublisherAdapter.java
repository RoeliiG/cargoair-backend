package be.kdg.cargoair.loading.adapter.out.messaging;

import be.kdg.cargoair.common.messages.LoadDeclaredFinalEvent;
import be.kdg.cargoair.config.PartnersRabbitTopology;
import be.kdg.cargoair.loading.adapter.config.LoadingRabbitTopology;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

import java.util.Date;

// the CPM goes to flight planning and to the partners, each send is retried on its own by the outbox
@Slf4j
@Component
@RequiredArgsConstructor
class LoadingRabbitPublisherAdapter {

    private final RabbitTemplate rabbitTemplate;
    private final MessageConverter jsonMessageConverter;

    @ApplicationModuleListener
    void publish(LoadDeclaredFinalEvent event) {
        send(LoadingRabbitTopology.EXCHANGE, LoadingRabbitTopology.LOAD_FINAL.formatted(event.flightId()), event);
    }

    @ApplicationModuleListener
    void publishCpm(LoadDeclaredFinalEvent event) {
        send(PartnersRabbitTopology.EXCHANGE, PartnersRabbitTopology.CPM, event);
    }

    // same identity as the flight messages: id, time and format version in the properties
    private void send(String exchange, String routingKey, LoadDeclaredFinalEvent event) {
        MessageProperties properties = new MessageProperties();
        properties.setMessageId(event.messageId().toString());
        properties.setTimestamp(Date.from(event.producedAt()));
        properties.setHeader("format-version", event.formatVersion());
        try {
            rabbitTemplate.send(exchange, routingKey, jsonMessageConverter.toMessage(event, properties));
        } catch (AmqpException e) {
            log.warn("Could not send CPM {} with routing key {}, it is sent again later", event.messageId(), routingKey);
            throw e;
        }
    }
}
