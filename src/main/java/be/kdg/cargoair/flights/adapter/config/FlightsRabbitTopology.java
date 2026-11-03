package be.kdg.cargoair.flights.adapter.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.FanoutExchange;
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
    private static final String DEAD_LETTER_EXCHANGE = "flights.dlx";
    private static final String DEAD_LETTER_QUEUE = SCHEDULE_FEED_QUEUE + ".dlq";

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
        return QueueBuilder.durable(SCHEDULE_FEED_QUEUE).deadLetterExchange(DEAD_LETTER_EXCHANGE).build();
    }

    @Bean
    FanoutExchange flightsDeadLetterExchange() {
        return new FanoutExchange(DEAD_LETTER_EXCHANGE);
    }

    @Bean
    Queue flightsDeadLetterQueue() {
        return QueueBuilder.durable(DEAD_LETTER_QUEUE).build();
    }

    @Bean
    Binding scheduleFeedBinding() {
        return BindingBuilder.bind(scheduleFeedQueue()).to(scheduleFeed()).with(SSM);
    }

    @Bean
    Binding flightsDeadLetterBinding() {
        return BindingBuilder.bind(flightsDeadLetterQueue()).to(flightsDeadLetterExchange());
    }
}
