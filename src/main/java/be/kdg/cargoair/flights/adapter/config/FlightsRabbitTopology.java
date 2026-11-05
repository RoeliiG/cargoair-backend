package be.kdg.cargoair.flights.adapter.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FlightsRabbitTopology {

    public static final String EXCHANGE = "flights.events";
    public static final String FLIGHT_CREATED = "flight.%s.created";
    public static final String DEPARTURE_ESTIMATED = "flight.%s.departure-estimated";
    public static final String ARRIVAL_ESTIMATED = "flight.%s.arrival-estimated";
    public static final String FLIGHT_DEPARTED = "flight.%s.departed";
    public static final String FLIGHT_LANDED = "flight.%s.landed";
    public static final String FLIGHT_REMOVED = "flight.%s.removed";

    // an SSM is a command with one handler, so a direct exchange
    public static final String SCHEDULE_FEED = "schedule.feed";
    public static final String SSM = "ssm";

    public static final String SCHEDULE_FEED_QUEUE = "flights.schedule-feed";
    public static final String LOADING_EVENTS_QUEUE = "flights.loading-events";

    // the CPM of load planning
    private static final String LOADING_EXCHANGE = "loading.events";
    private static final String LOAD_FINAL = "load.*.final";

    // two queues share one dead letter exchange, the queue name as routing key keeps their dead letters apart
    private static final String DEAD_LETTER_EXCHANGE = "flights.dlx";
    private static final String SCHEDULE_FEED_DLQ = SCHEDULE_FEED_QUEUE + ".dlq";
    private static final String LOADING_EVENTS_DLQ = LOADING_EVENTS_QUEUE + ".dlq";

    @Bean
    TopicExchange flightsEvents() {
        return new TopicExchange(EXCHANGE);
    }

    @Bean
    DirectExchange scheduleFeed() {
        return new DirectExchange(SCHEDULE_FEED);
    }

    @Bean
    Queue scheduleFeedQueue() {
        return QueueBuilder.durable(SCHEDULE_FEED_QUEUE)
                .deadLetterExchange(DEAD_LETTER_EXCHANGE)
                .deadLetterRoutingKey(SCHEDULE_FEED_QUEUE)
                .build();
    }

    @Bean
    Queue loadingEventsQueue() {
        return QueueBuilder.durable(LOADING_EVENTS_QUEUE)
                .deadLetterExchange(DEAD_LETTER_EXCHANGE)
                .deadLetterRoutingKey(LOADING_EVENTS_QUEUE)
                .build();
    }

    @Bean
    Binding scheduleFeedBinding() {
        return BindingBuilder.bind(scheduleFeedQueue()).to(scheduleFeed()).with(SSM);
    }

    @Bean
    Binding loadFinalBinding() {
        return BindingBuilder.bind(loadingEventsQueue()).to(new TopicExchange(LOADING_EXCHANGE)).with(LOAD_FINAL);
    }

    @Bean
    DirectExchange flightsDeadLetterExchange() {
        return new DirectExchange(DEAD_LETTER_EXCHANGE);
    }

    @Bean
    Queue scheduleFeedDeadLetterQueue() {
        return QueueBuilder.durable(SCHEDULE_FEED_DLQ).build();
    }

    @Bean
    Queue loadingEventsDeadLetterQueue() {
        return QueueBuilder.durable(LOADING_EVENTS_DLQ).build();
    }

    @Bean
    Binding scheduleFeedDeadLetterBinding() {
        return BindingBuilder.bind(scheduleFeedDeadLetterQueue()).to(flightsDeadLetterExchange())
                .with(SCHEDULE_FEED_QUEUE);
    }

    @Bean
    Binding loadingEventsDeadLetterBinding() {
        return BindingBuilder.bind(loadingEventsDeadLetterQueue()).to(flightsDeadLetterExchange())
                .with(LOADING_EVENTS_QUEUE);
    }
}
