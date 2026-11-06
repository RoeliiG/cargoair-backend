package be.kdg.cargoair.simulator;

import be.kdg.cargoair.common.messages.ScheduleMessage;
import be.kdg.cargoair.config.RabbitConfiguration;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

// sends on the same exchange as the real schedule system, flight planning declares it
@Slf4j
@Component
@Profile("dev")
@RequiredArgsConstructor
class SimulatorPublisher {

    private static final String SCHEDULE_FEED = "schedule.feed";
    private static final String SSM = "ssm";

    private final RabbitTemplate rabbitTemplate;
    private final MessageConverter jsonMessageConverter;

    void sendSchedule(ScheduleMessage message) {
        MessageProperties properties = RabbitConfiguration.messageProperties(message.messageId(),
                message.producedAt(), message.formatVersion());
        rabbitTemplate.send(SCHEDULE_FEED, SSM, jsonMessageConverter.toMessage(message, properties));
        log.info("Simulated SSM {} for flight {}", message.messageId(), message.flightNumber());
    }
}
