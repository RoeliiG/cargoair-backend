package be.kdg.cargoair.config;

import be.kdg.cargoair.common.messages.IntegrationMessage;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.json.JsonMapper;

// one JSON converter for the whole application, it only creates classes from our message package
@Configuration
class RabbitConfiguration {

    @Bean
    JacksonJsonMessageConverter jsonMessageConverter(JsonMapper jsonMapper) {
        return new JacksonJsonMessageConverter(jsonMapper, IntegrationMessage.class.getPackageName());
    }
}
