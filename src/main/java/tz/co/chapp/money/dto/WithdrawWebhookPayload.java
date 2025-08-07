package tz.co.chapp.money.dto;

import lombok.Data;

@Data
public class WithdrawWebhookPayload {
    private String reference; // Transaction reference (used to match ledger entry)
    private String status;    // e.g., "SUCCESS", "FAILED"
    private String phone;     // Phone to which funds were sent
}

