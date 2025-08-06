package tz.co.chapp.money.messaging;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE = "otp-exchange";
    public static final String ROUTING_KEY = "otp.logs";
    public static final String QUEUE = "otp-logs";

    @Bean
    public TopicExchange otpExchange() {
        return new TopicExchange(EXCHANGE);
    }

    @Bean
    public Queue otpQueue() {
        return new Queue(QUEUE);
    }

    @Bean
    public Binding otpBinding() {
        return BindingBuilder.bind(otpQueue()).to(otpExchange()).with(ROUTING_KEY);
    }
}

