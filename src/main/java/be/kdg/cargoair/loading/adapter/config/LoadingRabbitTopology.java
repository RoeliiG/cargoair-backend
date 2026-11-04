package be.kdg.cargoair.loading.adapter.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class LoadingRabbitTopology {

    public static final String EXCHANGE = "loading.events";
    public static final String LOAD_FINAL = "load.%s.final";

    // a ULD message is a command with one handler, so a direct exchange like the schedule feed
    public static final String CARGO_FEED = "cargo.feed";
    public static final String ULD = "uld";

    public static final String CARGO_FEED_QUEUE = "loading.cargo-feed";
    public static final String FLIGHTS_EVENTS_QUEUE = "loading.flights-events";

    // the flight events load planning needs, published by flight planning
    private static final String FLIGHTS_EXCHANGE = "flights.events";
    private static final String FLIGHT_CREATED = "flight.*.created";
    private static final String DEPARTURE_ESTIMATED = "flight.*.departure-estimated";
    private static final String FLIGHT_DEPARTED = "flight.*.departed";
    private static final String FLIGHT_REMOVED = "flight.*.removed";
    // two queues share one dead letter exchange, the queue name as routing key keeps their dead letters apart
    private static final String DEAD_LETTER_EXCHANGE = "loading.dlx";
    private static final String CARGO_FEED_DLQ = CARGO_FEED_QUEUE + ".dlq";
    private static final String FLIGHTS_EVENTS_DLQ = FLIGHTS_EVENTS_QUEUE + ".dlq";

    @Bean
    TopicExchange loadingEvents() {
        return new TopicExchange(EXCHANGE);
    }

    @Bean
    DirectExchange cargoFeed() {
        return new DirectExchange(CARGO_FEED);
    }

    @Bean
    Queue cargoFeedQueue() {
        return QueueBuilder.durable(CARGO_FEED_QUEUE)
                .deadLetterExchange(DEAD_LETTER_EXCHANGE)
                .deadLetterRoutingKey(CARGO_FEED_QUEUE)
                .build();
    }

    @Bean
    Queue loadingFlightsEventsQueue() {
        return QueueBuilder.durable(FLIGHTS_EVENTS_QUEUE)
                .deadLetterExchange(DEAD_LETTER_EXCHANGE)
                .deadLetterRoutingKey(FLIGHTS_EVENTS_QUEUE)
                .build();
    }

    @Bean
    Binding cargoFeedBinding() {
        return BindingBuilder.bind(cargoFeedQueue()).to(cargoFeed()).with(ULD);
    }

    @Bean
    Binding flightCreatedBinding() {
        return bindFlightEvent(FLIGHT_CREATED);
    }

    @Bean
    Binding departureEstimatedBinding() {
        return bindFlightEvent(DEPARTURE_ESTIMATED);
    }

    @Bean
    Binding flightDepartedBinding() {
        return bindFlightEvent(FLIGHT_DEPARTED);
    }

    @Bean
    Binding flightRemovedBinding() {
        return bindFlightEvent(FLIGHT_REMOVED);
    }

    @Bean
    DirectExchange loadingDeadLetterExchange() {
        return new DirectExchange(DEAD_LETTER_EXCHANGE);
    }

    @Bean
    Queue cargoFeedDeadLetterQueue() {
        return QueueBuilder.durable(CARGO_FEED_DLQ).build();
    }

    @Bean
    Queue loadingFlightsEventsDeadLetterQueue() {
        return QueueBuilder.durable(FLIGHTS_EVENTS_DLQ).build();
    }

    @Bean
    Binding cargoFeedDeadLetterBinding() {
        return BindingBuilder.bind(cargoFeedDeadLetterQueue()).to(loadingDeadLetterExchange()).with(CARGO_FEED_QUEUE);
    }

    @Bean
    Binding loadingFlightsEventsDeadLetterBinding() {
        return BindingBuilder.bind(loadingFlightsEventsDeadLetterQueue()).to(loadingDeadLetterExchange())
                .with(FLIGHTS_EVENTS_QUEUE);
    }

    private Binding bindFlightEvent(String routingKey) {
        return BindingBuilder.bind(loadingFlightsEventsQueue())
                .to(new TopicExchange(FLIGHTS_EXCHANGE))
                .with(routingKey);
    }
}
