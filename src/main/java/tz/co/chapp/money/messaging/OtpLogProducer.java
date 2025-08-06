package tz.co.chapp.money.messaging;

import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import tz.co.chapp.money.dto.OtpLogMessage;

import static tz.co.chapp.money.messaging.RabbitMQConfig.EXCHANGE;
import static tz.co.chapp.money.messaging.RabbitMQConfig.ROUTING_KEY;

@Service
@RequiredArgsConstructor
public class OtpLogProducer {

    private final RabbitTemplate rabbitTemplate;

    public void send(OtpLogMessage message) {
        rabbitTemplate.convertAndSend(EXCHANGE, ROUTING_KEY, message);
    }
}

