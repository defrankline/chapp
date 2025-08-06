package tz.co.chapp.money.service;

import org.springframework.stereotype.Service;
import tz.co.chapp.money.dto.RecipientDeliveryDto;

import java.util.List;

@Service
public interface NotificationService {
    void sendSms(List<RecipientDeliveryDto> destinations, String message);
    void sendSms(String destinationPhone, String message);

    boolean isValidPhoneNumber(String phoneNumber);
}
