package be.kdg.cargoair.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.modulith.events.FailedEventPublications;
import org.springframework.modulith.events.ResubmissionOptions;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

// events that could not be sent, for example while RabbitMQ was down, are tried again every 10 seconds
@Slf4j
@Component
@EnableScheduling
@RequiredArgsConstructor
class FailedPublicationResubmitter {

    private final FailedEventPublications failedEventPublications;

    @Scheduled(fixedDelay = 10_000)
    void resubmit() {
        // the filter is asked about every failed publication, we only use it to log which ones are sent again
        failedEventPublications.resubmit(ResubmissionOptions.defaults().withFilter(publication -> {
            log.info("Resubmitting {} of {}", publication.getEvent().getClass().getSimpleName(),
                    publication.getPublicationDate());
            return true;
        }));
    }
}
