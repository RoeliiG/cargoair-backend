package be.kdg.cargoair.config;

import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// the partner service of the course reads this exchange into its own queue, so we only declare the exchange
@Configuration
public class PartnersRabbitTopology {

    public static final String EXCHANGE = "partner-exchange";
    public static final String FLM = "flm";
    public static final String MVT = "mvt.%s";
    public static final String CPM = "cpm";

    @Bean
    TopicExchange partnerExchange() {
        return new TopicExchange(EXCHANGE);
    }
}
