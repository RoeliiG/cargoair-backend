package be.kdg.cargoair.config;

import be.kdg.cargoair.common.messages.IntegrationMessage;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.json.JsonMapper;

import java.time.Instant;
import java.util.Date;
import java.util.UUID;

// one JSON converter for the whole application, it only creates classes from our message package
@Configuration
public class RabbitConfiguration {

    @Bean
    JacksonJsonMessageConverter jsonMessageConverter(JsonMapper jsonMapper) {
        return new JacksonJsonMessageConverter(jsonMapper, IntegrationMessage.class.getPackageName());
    }

    // every message we send carries its id, time and format version in the properties, also a telegram that has no room for them
    public static MessageProperties messageProperties(UUID messageId, Instant producedAt, int formatVersion) {
        MessageProperties properties = new MessageProperties();
        properties.setMessageId(messageId.toString());
        properties.setTimestamp(Date.from(producedAt));
        properties.setHeader("format-version", formatVersion);
        return properties;
    }
}
