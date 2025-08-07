package tz.co.chapp.money.dto;

import lombok.Data;

import java.util.List;

@Data
public class DarajaB2CCallback {
    private Result Result;

    @Data
    public static class Result {
        private int ResultCode;
        private String ResultDesc;
        private String TransactionID;
        private String OriginatorConversationID;
        private ResultParameters ResultParameters;
    }

    @Data
    public static class ResultParameters {
        private List<Param> ResultParameter;
    }

    @Data
    public static class Param {
        private String Key;
        private Object Value;
    }
}


