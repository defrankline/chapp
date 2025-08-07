package tz.co.chapp.money.util;

import java.util.UUID;

public class TxnRefGenerator {
    public static String generate() {
        return "TXN-" + UUID.randomUUID();
    }
}

