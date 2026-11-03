package be.kdg.cargoair.config;

import lombok.RequiredArgsConstructor;
import org.springframework.modulith.events.FailedEventPublications;
import org.springframework.modulith.events.ResubmissionOptions;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

// events that could not be sent, for example while RabbitMQ was down, are tried again every 10 seconds
@Component
@EnableScheduling
@RequiredArgsConstructor
class FailedPublicationResubmitter {

    private final FailedEventPublications failedEventPublications;

    @Scheduled(fixedDelay = 10_000)
    void resubmit() {
        failedEventPublications.resubmit(ResubmissionOptions.defaults());
    }
}
