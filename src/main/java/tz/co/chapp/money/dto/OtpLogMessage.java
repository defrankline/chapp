package tz.co.chapp.money.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OtpLogMessage {
    private String phone;
    private String ip;
    private String status;
    private String reason;
    private LocalDateTime timestamp;
}

