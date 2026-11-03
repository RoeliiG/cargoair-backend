package be.kdg.cargoair.flights.adapter.out.messaging;

import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.support.converter.MessageConversionException;
import org.springframework.amqp.support.converter.MessageConverter;

import static java.nio.charset.StandardCharsets.US_ASCII;

// a telegram is not JSON but three lines of plain text
class MvtTelegramConverter implements MessageConverter {

    @Override
    public Message toMessage(Object object, MessageProperties properties) {
        MvtTelegram telegram = (MvtTelegram) object;
        properties.setContentType(MessageProperties.CONTENT_TYPE_TEXT_PLAIN);
        return new Message(telegram.toText().getBytes(US_ASCII), properties);
    }

    // we only send telegrams, reading the ones of partners is a later phase
    @Override
    public Object fromMessage(Message message) {
        throw new MessageConversionException("Telegrams from partners are not read yet");
    }
}
