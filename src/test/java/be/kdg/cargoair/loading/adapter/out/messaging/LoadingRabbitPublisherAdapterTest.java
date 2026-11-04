package be.kdg.cargoair.loading.adapter.out.messaging;

import be.kdg.cargoair.common.messages.LoadDeclaredFinalEvent;
import be.kdg.cargoair.common.messages.PlacedUld;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class LoadingRabbitPublisherAdapterTest {

    private static final UUID FLIGHT_ID = UUID.randomUUID();

    private final RabbitTemplate rabbitTemplate = mock(RabbitTemplate.class);
    private final LoadingRabbitPublisherAdapter adapter =
            new LoadingRabbitPublisherAdapter(rabbitTemplate, new JacksonJsonMessageConverter());

    private final LoadDeclaredFinalEvent cpm = new LoadDeclaredFinalEvent(FLIGHT_ID, "HJ221", LocalDate.of(2027, 1, 9),
            "BRU", List.of(new PlacedUld("AKE16689R7", "CL", new BigDecimal("1000"), "KG", "ATH")));

    @Test
    void cpmGoesToLoadingEventsWithItsOwnIdentity() {
        adapter.publish(cpm);

        MessageProperties properties = sent("loading.events", "load." + FLIGHT_ID + ".final").getMessageProperties();
        assertEquals(cpm.messageId().toString(), properties.getMessageId());
        assertEquals(Date.from(cpm.producedAt()), properties.getTimestamp());
        assertEquals(1, (int) properties.getHeader("format-version"));
        assertEquals(MessageProperties.CONTENT_TYPE_JSON, properties.getContentType());
    }

    @Test
    void cpmAlsoGoesToThePartners() {
        adapter.publishCpm(cpm);

        assertEquals(cpm.messageId().toString(), sent("partner-exchange", "cpm").getMessageProperties().getMessageId());
    }

    private Message sent(String exchange, String routingKey) {
        ArgumentCaptor<Message> captor = ArgumentCaptor.forClass(Message.class);
        verify(rabbitTemplate).send(eq(exchange), eq(routingKey), captor.capture());
        return captor.getValue();
    }
}
