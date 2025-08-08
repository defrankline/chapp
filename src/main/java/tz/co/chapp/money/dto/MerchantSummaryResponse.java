package tz.co.chapp.money.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class MerchantSummaryResponse {
    private String merchantName;
    private BigDecimal walletBalance;
    private BigDecimal todaySales;
    private BigDecimal weekSales;
    private BigDecimal monthSales;
}

