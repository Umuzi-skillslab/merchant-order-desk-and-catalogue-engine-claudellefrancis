package com.PayNestApplication.config;

import java.math.BigDecimal;
import java.util.Set;
public class RoutingConfig {

    private final BigDecimal amountThreshold;
    private final Set<String> supportedBanks;

    public RoutingConfig(
        BigDecimal amountThreshold,
        Set<String> supportedBanks) {
            this.amountThreshold = amountThreshold;
            this.supportedBanks = supportedBanks;
        }

        public BigDecimal getAmountThreshold() {
            return amountThreshold;
        }

        public Set<String> getSupportedBanks() {
            return supportedBanks;
        }
}