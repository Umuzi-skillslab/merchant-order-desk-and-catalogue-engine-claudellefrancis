package com.PayNestApplication.providers;

/**
 * The payment rails that routing can select. A rail is carried by a processor, which is set
 * in {@code RoutingConfig}.
 */
public enum PaymentProvider {

    /** Card rail, selected for a supported bank when available. */
    CARD,

    /** EFT rail, selected for high-value payments from a supported bank. */
    EFT,

    /** Wallet rail. No routing rule selects it, so routing never returns WALLET. */
    WALLET,

    /** Payflex rail, selected only as a fallback for a supported bank. */
    PAYFLEX

}