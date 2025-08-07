package tz.co.chapp.money.service;

import org.springframework.stereotype.Service;
import tz.co.chapp.money.dto.RecipientDeliveryDto;

import java.util.List;
import java.util.Map;

@Service
public interface NotificationService {
    void sendSms(List<RecipientDeliveryDto> destinations, String message);
    void sendSms(String destinationPhone, String message);

    boolean isValidPhoneNumber(String phoneNumber);

    void sendPushNotification(String token, String title, String body, Map<String, String> data);
}
