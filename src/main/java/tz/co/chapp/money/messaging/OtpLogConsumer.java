package tz.co.chapp.money.messaging;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import tz.co.chapp.money.dto.OtpLogMessage;

@Component
public class OtpLogConsumer {

    @RabbitListener(queues = "otp-logs")
    public void receive(OtpLogMessage msg) {
        System.out.println("📥 OTP LOG RECEIVED: " + msg);
    }
}
