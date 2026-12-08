package com.PayNestApplication.config;

import com.PayNestApplication.providers.BasePaymentProvider;
import com.PayNestApplication.providers.PaymentProvider;
import com.PayNestApplication.providers.ProviderA;
import com.PayNestApplication.providers.ProviderB;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public class RoutingConfig {

    private final BigDecimal amountThreshold;
    private final Set<String> supportedBanks;
    private final Map<PaymentProvider, BasePaymentProvider> railProviders;

    public RoutingConfig(
        BigDecimal amountThreshold,
        Set<String> supportedBanks) {
            this(amountThreshold, supportedBanks, Map.of());
        }

        public RoutingConfig(
            BigDecimal amountThreshold,
            Set<String> supportedBanks,
            Map<PaymentProvider, BasePaymentProvider> railProviders) {

                this.amountThreshold = Objects.requireNonNull(amountThreshold, "amountThreshold");
                this.supportedBanks = Collections.unmodifiableSet(new HashSet<>(Objects.requireNonNull(supportedBanks, "supportedBanks")));

                EnumMap<PaymentProvider, BasePaymentProvider> rails = new EnumMap<>(PaymentProvider.class);
                rails.putAll(Objects.requireNonNull(railProviders, "railProviders"));
                this.railProviders = Collections.unmodifiableMap(rails);
            }

            public static RoutingConfig defaultConfig() {
                return new RoutingConfig(
                    new BigDecimal("10000"),
                Set.of("ABSA", "FNB"),
            Map.of(
                PaymentProvider.CARD, new ProviderA(),
                PaymentProvider.EFT, new ProviderB(),
                PaymentProvider.PAYFLEX, new ProviderA()));
            }

        public BigDecimal getAmountThreshold() {
            return amountThreshold;
        }

        public Set<String> getSupportedBanks() {
            return supportedBanks;
        }

        public boolean isSupportedBank(String bankIdentifier) {
            return bankIdentifier != null && supportedBanks.contains(bankIdentifier);
        }

        public boolean isRailAvailable(PaymentProvider rail) {
            BasePaymentProvider processor = railProviders.get(rail);
            return processor != null && processor.isAvailable();
        }
}