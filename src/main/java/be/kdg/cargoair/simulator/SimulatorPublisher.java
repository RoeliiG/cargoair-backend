package be.kdg.cargoair.simulator;

import be.kdg.cargoair.common.messages.ScheduleMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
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

    void sendSchedule(ScheduleMessage message) {
        rabbitTemplate.convertAndSend(SCHEDULE_FEED, SSM, message);
        log.info("Simulated SSM {} for flight {}", message.messageId(), message.flightNumber());
    }
}
