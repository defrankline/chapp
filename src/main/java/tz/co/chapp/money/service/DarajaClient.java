package tz.co.chapp.money.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import tz.co.chapp.money.dto.DarajaB2CRequest;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DarajaClient {

    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${daraja.consumerKey}")
    private String consumerKey;

    @Value("${daraja.consumerSecret}")
    private String consumerSecret;

    @Value("${daraja.businessShortCode}")
    private String businessShortCode;

    @Value("${daraja.passkey}")
    private String passkey;

    @Value("${daraja.stkPushUrl}")
    private String stkPushUrl;

    @Value("${daraja.callbackUrl}")
    private String callbackUrl;

    @Value("${daraja.shortcode}")
    private String shortcode;

    @Value("${daraja.initiatorName}")
    private String initiatorName;

    @Value("${daraja.securityCredential}")
    private String securityCredential;

    @Value("${daraja.b2cUrl}")
    private String b2cUrl;


    private String accessToken;

    public void sendStkPush(String phone, BigDecimal amount, String reference, String reason) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String password = Base64.getEncoder().encodeToString((businessShortCode + passkey + timestamp).getBytes());

        String token = getAccessToken();

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, Object> payload = new HashMap<>();
        payload.put("BusinessShortCode", businessShortCode);
        payload.put("Password", password);
        payload.put("Timestamp", timestamp);
        payload.put("TransactionType", "CustomerPayBillOnline"); // Or "CustomerBuyGoodsOnline"
        payload.put("Amount", amount.intValue()); // Must be integer
        payload.put("PartyA", formatPhone(phone)); // Must start with 254...
        payload.put("PartyB", businessShortCode);
        payload.put("PhoneNumber", formatPhone(phone));
        payload.put("CallBackURL", callbackUrl);
        payload.put("AccountReference", reference);
        payload.put("TransactionDesc", reason != null ? reason : "Wallet top-up");


        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(payload, headers);
        restTemplate.postForEntity(stkPushUrl, entity, String.class);
    }

    private String formatPhone(String phone) {
        if (phone.startsWith("+")) {
            return phone.substring(1);
        } else if (phone.startsWith("0")) {
            return "254" + phone.substring(1);
        }
        return phone;
    }

    private String getAccessToken() {
        if (accessToken != null) return accessToken;

        String creds = consumerKey + ":" + consumerSecret;
        String basicAuth = Base64.getEncoder().encodeToString(creds.getBytes());

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Basic " + basicAuth);

        ResponseEntity<Map> response = restTemplate.exchange(
                "https://api.safaricom.co.ke/oauth/v1/generate?grant_type=client_credentials",
                HttpMethod.GET,
                new HttpEntity<>(headers),
                Map.class
        );

        accessToken = (String) response.getBody().get("access_token");
        return accessToken;
    }

    public void sendB2C(String phone, BigDecimal amount, String reference, String remarks) {
        String token = getAccessToken(); // Reuse STK method

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.setContentType(MediaType.APPLICATION_JSON);

        DarajaB2CRequest request = DarajaB2CRequest.builder()
                .InitiatorName(initiatorName)
                .SecurityCredential(securityCredential)
                .CommandID("BusinessPayment") // Or SalaryPayment, PromotionPayment
                .Amount(amount.intValue())
                .PartyA(shortcode)
                .PartyB(formatPhone(phone))
                .Remarks(remarks != null ? remarks : "Wallet Withdrawal")
                .QueueTimeOutURL(callbackUrl) // e.g. /fail
                .ResultURL(callbackUrl)       // e.g. /success
                .Occasion("Withdrawal")
                .build();

        HttpEntity<DarajaB2CRequest> entity = new HttpEntity<>(request, headers);
        ResponseEntity<String> response = restTemplate.postForEntity(b2cUrl, entity, String.class);

        System.out.printf("📤 Sent B2C to %s → Amount: %s → Ref: %s\n", phone, amount, reference);
    }

}

