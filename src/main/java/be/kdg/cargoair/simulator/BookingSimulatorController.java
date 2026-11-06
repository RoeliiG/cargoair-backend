package be.kdg.cargoair.simulator;

import be.kdg.cargoair.common.messages.UldMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;
import java.util.List;

// stands in for the cargo feed, only in the dev profile, the messages are handled like real ones
@Profile("dev")
@RestController
@RequestMapping("/api/simulator")
@RequiredArgsConstructor
public class BookingSimulatorController {

    private static final String CARGO_FEED = "cargo.feed";
    private static final String ULD = "uld";

    private final RabbitTemplate rabbitTemplate;
    private final MessageConverter jsonMessageConverter;

    @PreAuthorize("hasRole('admin')")
    @PostMapping("/bookings")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void book(@RequestBody List<BookingRequest> bookings) {
        for (BookingRequest booking : bookings) {
            UldMessage message = new UldMessage(booking.flightNumber(),
                    booking.scheduledDepartureDate().getDayOfMonth(), booking.departureAirport(), booking.uldCode(),
                    booking.weight(), booking.weightUnit(), booking.destination());
            send(message);
        }
    }

    // same identity as every other message: id, time and format version in the properties
    private void send(UldMessage message) {
        MessageProperties properties = new MessageProperties();
        properties.setMessageId(message.messageId().toString());
        properties.setTimestamp(Date.from(message.producedAt()));
        properties.setHeader("format-version", message.formatVersion());
        rabbitTemplate.send(CARGO_FEED, ULD, jsonMessageConverter.toMessage(message, properties));
    }
}
