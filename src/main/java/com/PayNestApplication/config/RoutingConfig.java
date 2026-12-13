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

/**
 * Holds every routing policy value so that rules never hard-code them.
 *
 * <ul>
 *   <li>{@code amountThreshold}: amounts strictly above this route to EFT for a supported bank.</li>
 *   <li>{@code supportedBanks}: a bank outside this set never receives a provider.</li>
 *   <li>{@code railProviders}: the processor that carries each payment rail. A rail is
 *       available only when its processor reports {@link BasePaymentProvider#isAvailable()}.</li>
 * </ul>
 *
 * The collections are copied and made unmodifiable, so the policy cannot change after construction.
 */

public class RoutingConfig {

    /**
     * Creates a policy with no rail mappings, so every rail is unavailable.
     */

    private final BigDecimal amountThreshold;
    private final Set<String> supportedBanks;
    private final Map<PaymentProvider, BasePaymentProvider> railProviders;

    /**
     * Creates a policy with explicit rail-to-processor mappings.
     *
     * @param amountThreshold amounts strictly above this use EFT
     * @param supportedBanks  banks that may receive a provider
     * @param railProviders   the processor carrying each rail; unmapped rails are unavailable
     */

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

        /**
        * Placeholder policy for demonstrations: a R10 000 threshold, banks ABSA and FNB,
        * CARD and PAYFLEX on Provider A, and EFT on Provider B.
        *
        * @return a new policy using the placeholder values
        */

            public static RoutingConfig defaultConfig() {
                return new RoutingConfig(
                    new BigDecimal("10000"),
                Set.of("ABSA", "FNB"),
            Map.of(
                PaymentProvider.CARD, new ProviderA(),
                PaymentProvider.EFT, new ProviderB(),
                PaymentProvider.PAYFLEX, new ProviderA()));
            }

            /** @return the amount above which EFT is preferred */
        public BigDecimal getAmountThreshold() {
            return amountThreshold;
        }

        /** @return the unmodifiable set of supported bank identifiers */
        public Set<String> getSupportedBanks() {
            return supportedBanks;
        }

        /**
        * @param bankIdentifier the bank on the transaction, may be {@code null}
        * @return {@code true} only when the bank is non-null and in the supported set
        */

        public boolean isSupportedBank(String bankIdentifier) {
            return bankIdentifier != null && supportedBanks.contains(bankIdentifier);
        }

        /**
        * @param rail the payment rail to check
        * @return {@code true} when the rail has a processor that reports itself available;
        *         {@code false} when the rail is unmapped or its processor is down
        */
        public boolean isRailAvailable(PaymentProvider rail) {
            BasePaymentProvider processor = railProviders.get(rail);
            return processor != null && processor.isAvailable();
        }
}