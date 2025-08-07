package tz.co.chapp.money.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class WebhookEvent {
    private String eventType;
    private String reference;
    private Object data;
    private LocalDateTime timestamp;
}

