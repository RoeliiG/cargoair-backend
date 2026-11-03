package be.kdg.cargoair.flights.adapter.out.messaging;

import be.kdg.cargoair.common.messages.EstimatedDepartureChangedEvent;
import be.kdg.cargoair.common.messages.FlightCreatedEvent;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Date;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

class FlightsRabbitPublisherAdapterTest {

    private static final UUID FLIGHT_ID = UUID.randomUUID();

    private final RabbitTemplate rabbitTemplate = mock(RabbitTemplate.class);
    private final FlightsRabbitPublisherAdapter adapter =
            new FlightsRabbitPublisherAdapter(rabbitTemplate, new JacksonJsonMessageConverter());

    private final EstimatedDepartureChangedEvent delayed = new EstimatedDepartureChangedEvent(FLIGHT_ID, 2, "HJ221",
            LocalDate.of(2027, 1, 9), "BRU", "SXBAA", Instant.parse("2027-01-09T06:45:00Z"));

    @Test
    void eventGoesToFlightsEventsWithItsOwnIdentity() {
        adapter.publish(delayed);

        Message message = sent("flights.events", "flight." + FLIGHT_ID + ".departure-estimated");
        MessageProperties properties = message.getMessageProperties();
        assertEquals(delayed.messageId().toString(), properties.getMessageId());
        assertEquals(Date.from(delayed.producedAt()), properties.getTimestamp());
        assertEquals(1, (int) properties.getHeader("format-version"));
        assertEquals(MessageProperties.CONTENT_TYPE_JSON, properties.getContentType());
    }

    @Test
    void flmAlsoGoesToThePartners() {
        FlightCreatedEvent created = new FlightCreatedEvent(FLIGHT_ID, 1, "HJ221", LocalDate.of(2027, 1, 9), "BRU",
                "ATH", "SXBAA", Instant.parse("2027-01-09T06:30:00Z"), Instant.parse("2027-01-09T09:45:00Z"));

        adapter.publishFlm(created);

        Message message = sent("partner-exchange", "flm");
        assertEquals(created.messageId().toString(), message.getMessageProperties().getMessageId());
    }

    @Test
    void telegramIsPlainTextWithItsOwnStableId() {
        adapter.publishTelegram(delayed);
        adapter.publishTelegram(delayed);

        ArgumentCaptor<Message> captor = ArgumentCaptor.forClass(Message.class);
        verify(rabbitTemplate, times(2)).send(eq("partner-exchange"), eq("mvt.ed"), captor.capture());
        Message first = captor.getAllValues().get(0);
        Message second = captor.getAllValues().get(1);

        assertEquals("MVT\nHJ221/09.SXBAA.BRU\nED0645", new String(first.getBody(), StandardCharsets.US_ASCII));
        assertEquals(MessageProperties.CONTENT_TYPE_TEXT_PLAIN, first.getMessageProperties().getContentType());
        // a resend of the same event must carry the same id, but never the id of the JSON event
        assertEquals(first.getMessageProperties().getMessageId(), second.getMessageProperties().getMessageId());
        assertNotEquals(delayed.messageId().toString(), first.getMessageProperties().getMessageId());
    }

    private Message sent(String exchange, String routingKey) {
        ArgumentCaptor<Message> captor = ArgumentCaptor.forClass(Message.class);
        verify(rabbitTemplate).send(eq(exchange), eq(routingKey), captor.capture());
        return captor.getValue();
    }
}
