package be.kdg.cargoair.flights.adapter.out.messaging;

import be.kdg.cargoair.common.messages.EstimatedArrivalChangedEvent;
import be.kdg.cargoair.common.messages.EstimatedDepartureChangedEvent;
import be.kdg.cargoair.common.messages.FlightCreatedEvent;
import be.kdg.cargoair.common.messages.FlightDepartedEvent;
import be.kdg.cargoair.common.messages.FlightLandedEvent;
import be.kdg.cargoair.common.messages.FlightRemovedEvent;
import be.kdg.cargoair.common.messages.IntegrationMessage;
import be.kdg.cargoair.config.PartnersRabbitTopology;
import be.kdg.cargoair.flights.adapter.config.FlightsRabbitTopology;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Date;
import java.util.UUID;

import static java.nio.charset.StandardCharsets.UTF_8;

// every method sends one message after the commit, so a failed send is retried on its own by the outbox
@Slf4j
@Component
@RequiredArgsConstructor
class FlightsRabbitPublisherAdapter {

    private static final int TELEGRAM_FORMAT_VERSION = 1;

    private final RabbitTemplate rabbitTemplate;
    private final MessageConverter jsonMessageConverter;
    private final MvtTelegramConverter telegramConverter = new MvtTelegramConverter();

    @ApplicationModuleListener
    void publish(FlightCreatedEvent event) {
        sendJson(FlightsRabbitTopology.EXCHANGE, FlightsRabbitTopology.FLIGHT_CREATED.formatted(event.flightId()), event);
    }

    @ApplicationModuleListener
    void publishFlm(FlightCreatedEvent event) {
        sendJson(PartnersRabbitTopology.EXCHANGE, PartnersRabbitTopology.FLM, event);
    }

    @ApplicationModuleListener
    void publish(EstimatedDepartureChangedEvent event) {
        sendJson(FlightsRabbitTopology.EXCHANGE, FlightsRabbitTopology.DEPARTURE_ESTIMATED.formatted(event.flightId()), event);
    }

    @ApplicationModuleListener
    void publishTelegram(EstimatedDepartureChangedEvent event) {
        sendTelegram(new MvtTelegram(MovementType.ED, event.flightNumber(), event.scheduledDepartureDate(),
                event.aircraftRegistration(), event.departureAirport(), event.etd()), event);
    }

    @ApplicationModuleListener
    void publish(EstimatedArrivalChangedEvent event) {
        sendJson(FlightsRabbitTopology.EXCHANGE, FlightsRabbitTopology.ARRIVAL_ESTIMATED.formatted(event.flightId()), event);
    }

    @ApplicationModuleListener
    void publishTelegram(EstimatedArrivalChangedEvent event) {
        sendTelegram(new MvtTelegram(MovementType.EA, event.flightNumber(), event.scheduledDepartureDate(),
                event.aircraftRegistration(), event.arrivalAirport(), event.eta()), event);
    }

    @ApplicationModuleListener
    void publish(FlightDepartedEvent event) {
        sendJson(FlightsRabbitTopology.EXCHANGE, FlightsRabbitTopology.FLIGHT_DEPARTED.formatted(event.flightId()), event);
    }

    @ApplicationModuleListener
    void publishTelegram(FlightDepartedEvent event) {
        sendTelegram(new MvtTelegram(MovementType.AD, event.flightNumber(), event.scheduledDepartureDate(),
                event.aircraftRegistration(), event.departureAirport(), event.atd()), event);
    }

    @ApplicationModuleListener
    void publish(FlightLandedEvent event) {
        sendJson(FlightsRabbitTopology.EXCHANGE, FlightsRabbitTopology.FLIGHT_LANDED.formatted(event.flightId()), event);
    }

    @ApplicationModuleListener
    void publishTelegram(FlightLandedEvent event) {
        sendTelegram(new MvtTelegram(MovementType.AA, event.flightNumber(), event.scheduledDepartureDate(),
                event.aircraftRegistration(), event.arrivalAirport(), event.ata()), event);
    }

    @ApplicationModuleListener
    void publish(FlightRemovedEvent event) {
        sendJson(FlightsRabbitTopology.EXCHANGE, FlightsRabbitTopology.FLIGHT_REMOVED.formatted(event.flightId()), event);
    }

    private void sendJson(String exchange, String routingKey, IntegrationMessage event) {
        MessageProperties properties = identity(event.messageId(), event.producedAt(), event.formatVersion());
        send(exchange, routingKey, jsonMessageConverter.toMessage(event, properties));
    }

    // the telegram gets its own id, derived from the event, so a resend keeps the same id
    private void sendTelegram(MvtTelegram telegram, IntegrationMessage event) {
        UUID telegramId = UUID.nameUUIDFromBytes((event.messageId() + telegram.type().name()).getBytes(UTF_8));
        MessageProperties properties = identity(telegramId, event.producedAt(), TELEGRAM_FORMAT_VERSION);
        String routingKey = PartnersRabbitTopology.MVT.formatted(telegram.type().name().toLowerCase());
        send(PartnersRabbitTopology.EXCHANGE, routingKey, telegramConverter.toMessage(telegram, properties));
    }

    // shortcut: no publisher confirms, a message the broker drops still counts as sent; upgrade with publisher-confirm-type=simple and waitForConfirmsOrDie
    private void send(String exchange, String routingKey, Message message) {
        try {
            rabbitTemplate.send(exchange, routingKey, message);
        } catch (AmqpException e) {
            log.warn("Could not send message {} with routing key {}, it is sent again later",
                    message.getMessageProperties().getMessageId(), routingKey);
            throw e;
        }
    }

    // every message carries its id, time and version in the properties, the telegram text has no room for them
    private static MessageProperties identity(UUID messageId, Instant producedAt, int formatVersion) {
        MessageProperties properties = new MessageProperties();
        properties.setMessageId(messageId.toString());
        properties.setTimestamp(Date.from(producedAt));
        properties.setHeader("format-version", formatVersion);
        return properties;
    }
}
