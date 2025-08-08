package tz.co.chapp.money.enums;

public enum FloatTxnType {
    INFLOW,    // e.g. Top-up via Selcom
    OUTFLOW,   // e.g. Withdraw to Vodacom
    ADJUSTMENT, // Manual
    DEPOSIT,
    WITHDRAWAL
}

