package tz.co.chapp.money.dto;

import lombok.*;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
public class RecipientDeliveryDto implements Serializable {
    private String followupCode;
    private String mobileNumber;
}