package tz.co.chapp.money.dto;

import lombok.Data;

@Data
public class MerchantApplicationRequest {
    private String businessName;
    private String businessLicense;
    private String tinNumber;
    private String contactEmail;
    private String contactPhone;
    private String address;
    private String logoUrl;
}

