package com.PayNestApplication.config;

import com.PayNestApplication.providers.BasePaymentProvider;
import com.PayNestApplication.providers.PaymentProvider;
import com.PayNestApplication.providers.ProviderA;
import com.PayNestApplication.providers.ProviderB;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Holds every routing and risk policy value so that rules and evaluators never hard-code them.
 *
 * <ul>
 *   <li>{@code amountThreshold}: amounts strictly above this route to EFT for a supported bank.</li>
 *   <li>{@code supportedBanks}: a bank outside this set never receives a provider.</li>
 *   <li>{@code railProviders}: the processor that carries each payment rail. A rail is
 *       available only when its processor reports {@link BasePaymentProvider#isAvailable()}.</li>
 *   <li>{@code mediumRiskThreshold} and {@code highRiskThreshold}: the amount tiers for risk.</li>
 *   <li>{@code velocityLimit} and {@code velocityWindow}: how many attempts from one bank,
 *       within how long, raise the risk tier.</li>
 * </ul>
 *
 * The collections are copied and made unmodifiable, so the policy cannot change after construction.
 */
public class RoutingConfig {

    /**
     * Returns the upstream processor assigned to a payment rail.
     *
     * @param rail the selected payment rail
     * @return the processor, or empty when no processor is configured
     */
    public Optional<BasePaymentProvider> getProcessor(PaymentProvider rail) {
        return Optional.ofNullable(railProviders.get(rail));
    }

    private final Set<PaymentProvider> primaryRails;

    private static final Set<PaymentProvider> DEFAULT_PRIMARY_RAILS =
    Set.of(
        PaymentProvider.CARD,
        PaymentProvider.EFT,
        PaymentProvider.WALLET
    );

    /** Default medium risk threshold: 10 000. */
    public static final BigDecimal DEFAULT_MEDIUM_RISK_THRESHOLD = new BigDecimal("10000");

    /** Default high risk threshold: 50 000. */
    public static final BigDecimal DEFAULT_HIGH_RISK_THRESHOLD = new BigDecimal("50000");

    /** Default velocity limit: 3 attempts. */
    public static final int DEFAULT_VELOCITY_LIMIT = 3;

    /** Default velocity window: 10 minutes. */
    public static final Duration DEFAULT_VELOCITY_WINDOW = Duration.ofMinutes(10);

    private final BigDecimal amountThreshold;
    private final Set<String> supportedBanks;
    private final Map<PaymentProvider, BasePaymentProvider> railProviders;
    private final BigDecimal mediumRiskThreshold;
    private final BigDecimal highRiskThreshold;
    private final int velocityLimit;
    private final Duration velocityWindow;

    /**
     * Creates a policy with no rail mappings, so every rail is unavailable.
     * Risk settings use the defaults.
     *
     * @param amountThreshold amounts strictly above this use EFT
     * @param supportedBanks  banks that may receive a provider
     */
    public RoutingConfig(
            BigDecimal amountThreshold,
            Set<String> supportedBanks) {

        this(amountThreshold, supportedBanks, Map.of());
    }

    /**
     * Creates a policy with explicit rail-to-processor mappings. Risk settings use the defaults.
     *
     * @param amountThreshold amounts strictly above this use EFT
     * @param supportedBanks  banks that may receive a provider
     * @param railProviders   the processor carrying each rail; unmapped rails are unavailable
     */
    public RoutingConfig(
            BigDecimal amountThreshold,
            Set<String> supportedBanks,
            Map<PaymentProvider, BasePaymentProvider> railProviders) {

        this(amountThreshold, supportedBanks, railProviders,
                DEFAULT_MEDIUM_RISK_THRESHOLD, DEFAULT_HIGH_RISK_THRESHOLD,
                DEFAULT_VELOCITY_LIMIT, DEFAULT_VELOCITY_WINDOW);
    }

    /**
     * Creates a complete policy, including the risk settings.
     *
     * @param amountThreshold    amounts strictly above this use EFT
     * @param supportedBanks     banks that may receive a provider
     * @param railProviders      the processor carrying each rail; unmapped rails are unavailable
     * @param mediumRiskThreshold amounts at or above this are at least MEDIUM risk
     * @param highRiskThreshold  amounts at or above this are HIGH risk; must not be below the medium threshold
     * @param velocityLimit      attempts from one bank within the window that raise the risk tier; at least 1
     * @param velocityWindow     the time window for counting attempts; must be positive
     * @throws IllegalArgumentException if the high threshold is below the medium threshold, the limit is below 1,
     *                                  or the window is not positive
     */
    public RoutingConfig(
            BigDecimal amountThreshold,
            Set<String> supportedBanks,
            Map<PaymentProvider, BasePaymentProvider> railProviders,
            BigDecimal mediumRiskThreshold,
            BigDecimal highRiskThreshold,
            int velocityLimit,
            Duration velocityWindow) {

        this.primaryRails = DEFAULT_PRIMARY_RAILS;
        this.amountThreshold = Objects.requireNonNull(amountThreshold, "amountThreshold");
        this.supportedBanks = Collections.unmodifiableSet(
                new HashSet<>(Objects.requireNonNull(supportedBanks, "supportedBanks")));

        EnumMap<PaymentProvider, BasePaymentProvider> rails = new EnumMap<>(PaymentProvider.class);
        rails.putAll(Objects.requireNonNull(railProviders, "railProviders"));
        this.railProviders = Collections.unmodifiableMap(rails);

        this.mediumRiskThreshold = Objects.requireNonNull(mediumRiskThreshold, "mediumRiskThreshold");
        this.highRiskThreshold = Objects.requireNonNull(highRiskThreshold, "highRiskThreshold");
        if (highRiskThreshold.compareTo(mediumRiskThreshold) < 0) {
            throw new IllegalArgumentException("highRiskThreshold must not be below mediumRiskThreshold");
        }

        if (velocityLimit < 1) {
            throw new IllegalArgumentException("velocityLimit must be at least 1");
        }
        this.velocityLimit = velocityLimit;

        this.velocityWindow = Objects.requireNonNull(velocityWindow, "velocityWindow");
        if (velocityWindow.isZero() || velocityWindow.isNegative()) {
            throw new IllegalArgumentException("velocityWindow must be positive");
        }
    }

    /**
     * Placeholder policy for demonstrations: a R10 000 routing threshold, banks ABSA and FNB,
     * CARD on Provider A, EFT and PAYFLEX on Provider B, and the default risk settings.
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
                PaymentProvider.PAYFLEX, new ProviderB()));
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

        /**
     * EFT qualifies when the amount is strictly above the threshold and the EFT rail is available.
     *
     * @param amount the transaction amount
     * @return {@code true} when EFT qualifies for this amount
     */
    public boolean isEftQualified(BigDecimal amount) {
        return amount.compareTo(amountThreshold) > 0 && isRailAvailable(PaymentProvider.EFT);
    }

    /**
     * CARD qualifies when the CARD rail is available.
     *
     * @return {@code true} when CARD qualifies
     */
    public boolean isCardQualified() {
        return isRailAvailable(PaymentProvider.CARD);
    }

    /**
     * WALLET qualifies when its assigned processor is available
     *
     * @return true when WALLET is available
     */

    public boolean isWalletQualified() {
        return isRailAvailable(PaymentProvider.WALLET);
    }

    /**
     * A primary rail qualifies when CARD or EFT qualifies. Fallback is used only when this is false.
     * This is the single place that defines primary eligibility.
     *
     * @param amount the transaction amount
     * @return {@code true} when at least one primary rail qualifies
     */
    public boolean isPrimaryRailQualified(BigDecimal amount) {
        return isCardQualified() || isEftQualified(amount) || isWalletQualified();
    }

    /** @return the amount at or above which the risk tier is MEDIUM */
    public BigDecimal getMediumRiskThreshold() {
        return mediumRiskThreshold;
    }

    /** @return the amount at or above which the risk tier is HIGH */
    public BigDecimal getHighRiskThreshold() {
        return highRiskThreshold;
    }

    /** @return the number of attempts from one bank within the window that raise the risk tier */
    public int getVelocityLimit() {
        return velocityLimit;
    }

    /** @return the time window for counting attempts from one bank */
    public Duration getVelocityWindow() {
        return velocityWindow;
    }
}