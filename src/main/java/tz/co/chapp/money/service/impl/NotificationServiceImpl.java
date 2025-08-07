package tz.co.chapp.money.service.impl;

import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.configurationprocessor.json.JSONException;
import org.springframework.boot.configurationprocessor.json.JSONObject;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import tz.co.chapp.money.dto.RecipientDeliveryDto;
import tz.co.chapp.money.service.NotificationService;

import java.io.IOException;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Service
public class NotificationServiceImpl implements NotificationService {
    @Value("${bulksms.sender.id}")
    private String senderId;

    @Value("${fcm.server-key}")
    private String fcmServerKey;

    private final RestTemplate restTemplate = new RestTemplate();

    @Override
    public void sendSms(List<RecipientDeliveryDto> destinations, String message) {
        try{
            List<String> items = new ArrayList<>();
            for (RecipientDeliveryDto dest : destinations) {
                String phone = dest.getMobileNumber().replaceAll(" ", "");
                if (!isValidPhoneNumber(phone)) {
                    items.add(phone);
                }
            }

            JSONObject jo = new JSONObject();
            jo.put("from", senderId);
            jo.put("to", items);
            jo.put("text", message);
            jo.put("reference", UUID.randomUUID().toString());//SMS ID saved later

            OkHttpClient client = new OkHttpClient().newBuilder().build();
            MediaType mediaType = MediaType.parse("application/json");
            RequestBody body = RequestBody.create(mediaType, jo.toString());
            Request request = new Request.Builder().url("https://messaging-service.co.tz/api/sms/v1/text/single")
                    .method("POST", body).addHeader("Authorization", "Basic a2FjaGluZ2E6Q2hyaXNAMjAxNSE=")
                    .addHeader("Content-Type", "application/json")
                    .addHeader("Accept", "application/json").build();
            Response response = client.newCall(request).execute();
            System.out.println(response);
        } catch (IOException | JSONException e){
            log.error("Error sending sms", e);
        }
    }

    @Override
    public void sendSms(String destinationPhone, String message) {
        RecipientDeliveryDto recipientDeliveryDto = new RecipientDeliveryDto();
        recipientDeliveryDto.setMobileNumber(destinationPhone);
        recipientDeliveryDto.setFollowupCode(UUID.randomUUID().toString());
        List<RecipientDeliveryDto> destinations = new ArrayList<>();
        destinations.add(recipientDeliveryDto);
        try{
            List<String> items = new ArrayList<>();
            for (RecipientDeliveryDto dest : destinations) {
                String phone = dest.getMobileNumber().replaceAll(" ", "");
                if (!isValidPhoneNumber(phone)) {
                    items.add(phone);
                }
            }

            JSONObject jo = new JSONObject();
            jo.put("from", senderId);
            jo.put("to", items);
            jo.put("text", message);
            jo.put("reference", UUID.randomUUID().toString());//SMS ID saved later

            OkHttpClient client = new OkHttpClient().newBuilder().build();
            MediaType mediaType = MediaType.parse("application/json");
            RequestBody body = RequestBody.create(mediaType, jo.toString());
            Request request = new Request.Builder().url("https://messaging-service.co.tz/api/sms/v1/text/single")
                    .method("POST", body).addHeader("Authorization", "Basic a2FjaGluZ2E6Q2hyaXNAMjAxNSE=")
                    .addHeader("Content-Type", "application/json")
                    .addHeader("Accept", "application/json").build();
            Response response = client.newCall(request).execute();
            System.out.println(response);
        } catch (IOException | JSONException e){
            log.error("Error sending sms", e);
        }
    }

    @Override
    public boolean isValidPhoneNumber(String phoneNumber) {
        String tanzaniaPhoneRegex = "(\\+255|255|0)(61|62|63|64|65|66|67|68|69|71|72|73|74|75|76|77|78|79)\\d{7}";
        Pattern pattern = Pattern.compile(tanzaniaPhoneRegex);
        Matcher matcher = pattern.matcher(phoneNumber);
        return matcher.matches();
    }

    public void sendPushNotification(String token, String title, String body, Map<String, String> data) {
        String url = "https://fcm.googleapis.com/fcm/send";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(org.springframework.http.MediaType.APPLICATION_JSON);
        headers.setBearerAuth(fcmServerKey);

        Map<String, Object> payload = new HashMap<>();
        payload.put("to", token);

        Map<String, Object> notification = new HashMap<>();
        notification.put("title", title);
        notification.put("body", body);

        payload.put("notification", notification);
        payload.put("data", data);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(payload, headers);

        try {
            restTemplate.postForEntity(url, entity, String.class);
        } catch (Exception e) {
            System.out.println("❌ Failed to send FCM push: " + e.getMessage());
        }
    }
}
