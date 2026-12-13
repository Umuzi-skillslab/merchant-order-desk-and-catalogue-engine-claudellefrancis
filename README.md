# PayNest – Unified Checkout Across Payment Rails

## Project Overview

PayNest is a Java-based checkout application that demonstrates how a single order can be processed through multiple payment methods using object-oriented programming principles.

The project implements a unified payment system using **interfaces and polymorphism**, allowing customers to complete an order using different payment rails without changing the underlying order calculation or checkout logic.

On top of the payment architecture, a **routing and risk layer** decides which payment rail carries each transaction, and records every decision in a structured audit line.

## Project Objectives

The main objectives of this project are to:

- Implement a common payment interface.
- Support multiple payment methods through a unified checkout process.
- Apply polymorphism to process payments without depending on specific payment implementations.
- Calculate the order grand total using existing order and order-item calculations.
- Route each transaction to a payment rail using configurable rules, with a bank gate and an explicit fallback.
- Assess the risk of each transaction from stated inputs: amount thresholds and recent attempts per bank.
- Record every routing decision so that it can be reviewed.
- Handle successful and unsuccessful payment outcomes.
- Use JUnit 5 to test payment processing, routing, risk and order calculations.

## Technologies Used

| Technology | Purpose |
|---|---|
| Java 21 | Application development |
| Maven | Project and dependency management |
| JUnit 5 | Unit testing |
| Visual Studio Code | Development environment |
| Git and GitHub | Version control and project hosting |

## Project Structure

```text
unified-checkout-across-payment-rails/
│
├── pom.xml
├── README.md
│
└── src/
    ├── main/
    │   └── java/
    │       └── com/
    │           └── PayNestApplication/
    │               │
    │               ├── app/
    │               │   └── PayNestApplication.java
    │               │
    │               ├── config/
    │               │   └── RoutingConfig.java
    │               │
    │               ├── domain/
    │               │   ├── Customer.java
    │               │   ├── Order.java
    │               │   ├── OrderItem.java
    │               │   ├── Product.java
    │               │   └── Transaction.java
    │               │
    │               ├── payment/
    │               │   ├── CardPayment.java
    │               │   ├── EftPayment.java
    │               │   ├── PayflexPayment.java
    │               │   ├── PaymentMethod.java
    │               │   ├── PaymentProcessor.java
    │               │   └── WalletPayment.java
    │               │
    │               ├── providers/
    │               │   ├── BasePaymentProvider.java
    │               │   ├── PaymentProvider.java
    │               │   ├── ProviderA.java
    │               │   └── ProviderB.java
    │               │
    │               ├── risk/
    │               │   ├── BasicRiskEvaluator.java
    │               │   ├── RiskEvaluator.java
    │               │   └── RiskLevel.java
    │               │
    │               ├── routing/
    │               │   ├── DecisionLogger.java
    │               │   ├── DefaultRoutingEngine.java
    │               │   ├── RouteDecision.java
    │               │   └── RoutingEngine.java
    │               │
    │               ├── rules/
    │               │   ├── AbstractRoutingRule.java
    │               │   ├── AmountRoutingRule.java
    │               │   ├── BankSupportRule.java
    │               │   ├── FallbackRule.java
    │               │   └── RoutingRule.java
    │               │
    │               └── service/
    │                   └── OrderService.java
    │
    └── test/
        └── java/
            └── com/
                └── PayNestApplication/
                    │
                    ├── domain/
                    │   └── OrderTest.java
                    │
                    ├── payment/
                    │   └── PaymentMethodTest.java
                    │
                    ├── risk/
                    │   └── BasicRiskEvaluatorTest.java
                    │
                    ├── routing/
                    │   └── DefaultRoutingEngineTest.java
                    │
                    └── service/
                        └── OrderServiceTest.java
```

## Payment Architecture

### 1. PaymentMethod Interface

The `PaymentMethod` interface defines the standard contract that every payment implementation must follow.

It contains two methods:

```java
public interface PaymentMethod {

    boolean processPayment(double amount);

    String getPaymentType();
}
```

- `processPayment(double amount)` processes the payment and returns a boolean indicating whether the payment was successful.
- `getPaymentType()` identifies the payment method being used.

This interface ensures that all payment implementations follow the same structure.

### 2. Supported Payment Methods

PayNest currently supports four payment implementations:

| Payment Method | Class |
|---|---|
| Card | CardPayment |
| EFT | EftPayment |
| Wallet | WalletPayment |
| Payflex | PayflexPayment |

Each class implements the `PaymentMethod` interface and provides its own payment-processing behaviour.

### 3. PaymentProcessor

The `PaymentProcessor` class provides a central point for processing payments.

It accepts the `PaymentMethod` interface rather than a specific payment implementation.

This allows the processor to work with any class that implements the interface.

The processor:

- Receives the selected payment method and payment amount.
- Calls the payment implementation.
- Checks whether the payment was successful.
- Displays the appropriate success or failure message.
- Returns the payment result.

### 4. Order Checkout

The `Order` class contains the checkout functionality.

Before payment is processed, the application calculates the grand total by adding the totals of all order items.

The calculated amount is then passed to the payment processor.

The checkout method returns:

- `true` when payment is successful.
- `false` when payment fails.

A successful payment results in an order completion confirmation. A failed payment is handled centrally and does not result in a successful order completion message.

## How Polymorphism Is Implemented

One of the main design principles demonstrated in this project is polymorphism.

Instead of creating separate checkout methods for card, EFT, wallet and Payflex payments, the application uses the common `PaymentMethod` interface.

For example:

```java
PaymentMethod paymentMethod = new PayflexPayment(5000.00);

order.checkout(paymentMethod);
```

The same checkout method works with every implementation of `PaymentMethod`.

This approach reduces code duplication, improves maintainability and makes the application easier to extend.

## Adding a New Payment Method

The application is designed to support additional payment methods without modifying the existing order calculation or checkout architecture.

To add a payment method, create a class that implements `PaymentMethod`:

```java
public class ExamplePayment implements PaymentMethod {

    @Override
    public boolean processPayment(double amount) {
        // Return true when the payment succeeds, false when it fails.
        return true;
    }

    @Override
    public String getPaymentType() {
        return "EXAMPLE";
    }
}
```

The new implementation can then be selected in the application without changing the existing order calculation or generic payment processor.

If the new method should also be routed automatically, it needs a rail in `PaymentProvider`, a mapping in `RoutingConfig.railProviders`, and a rule with its own priority. See the routing design section below.

## Getting Started

### Prerequisites

Before running the application, ensure that you have installed:

- Java Development Kit (JDK) 21 or later.
- Apache Maven.
- Visual Studio Code or another Java-compatible IDE.
- Git (optional, for cloning the repository).

### Clone the Repository

```bash
git clone https://github.com/Umuzi-skillslab/merchant-order-desk-and-catalogue-engine-claudellefrancis.git
```

Navigate into the project directory:

```bash
cd unified-checkout-across-payment-rails
```

### Build the Project

Run the following command to compile the application:

```bash
mvn clean compile
```

### Run the Application

To launch PayNest using Maven:

```bash
mvn exec:java
```

### Run the Unit Tests

To execute the JUnit 5 tests, run:

```bash
mvn clean test
```

Maven will compile the application, compile the test classes and execute the available unit tests.

## Testing

JUnit 5 is used to verify the application's functionality.

The project includes the following test classes:

| Test Class | Testing Focus |
|---|---|
| OrderTest | Product price validation and order totals. |
| PaymentMethodTest | Card, EFT, wallet and Payflex payments, insufficient-funds outcomes and the Payflex label. |
| BasicRiskEvaluatorTest | Risk tiers at and around the thresholds, the velocity check, the velocity window and custom configuration. |
| DefaultRoutingEngineTest | Routing decisions, the bank gate, fallback, the no-provider case and duplicate-priority rejection. |
| OrderServiceTest | Existing order service functionality. |

### Test Results

The project passes all 32 unit tests.

```text
[INFO] Tests run: 5,  Failures: 0, Errors: 0, Skipped: 0 -- OrderTest
[INFO] Tests run: 5,  Failures: 0, Errors: 0, Skipped: 0 -- PaymentMethodTest
[INFO] Tests run: 11, Failures: 0, Errors: 0, Skipped: 0 -- BasicRiskEvaluatorTest
[INFO] Tests run: 8,  Failures: 0, Errors: 0, Skipped: 0 -- DefaultRoutingEngineTest
[INFO] Tests run: 3,  Failures: 0, Errors: 0, Skipped: 0 -- OrderServiceTest
[INFO] Tests run: 32, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

The tests confirm that:

- Order totals are calculated correctly and invalid product prices are rejected.
- Card, EFT and wallet payments are processed, and insufficient-funds outcomes are handled.
- Routing sends a low-amount transaction for a supported bank to CARD, and a high-amount transaction to EFT.
- An unsupported bank receives no provider, and the bank gate stops routing before any rule runs.
- Fallback to PAYFLEX happens only when no primary rail qualifies.
- A decision with no available rail returns no provider rather than a default.
- Risk tiers are correct at each threshold boundary and are read from `RoutingConfig`.
- Attempts inside the velocity window raise the risk tier, and attempts outside it do not.

## Routing and Risk Test Coverage

### Routing: `DefaultRoutingEngineTest`

| Test | Scenario | What it confirms |
|---|---|---|
| shouldRouteLowAmountSupportedBankToCard | 500 at ABSA, CARD available | CARD is selected, `fallbackUsed=false`, applied rules are gate, amount rule, bank rule. |
| shouldRouteHighAmountSupportedBankToEft | 25000 at FNB, EFT available | EFT is selected by the amount rule; the bank rule is never reached. |
| shouldRejectUnsupportedBankBeforeAnyRule | 25000 at BANK_Z | No provider; reason names the bank; only the gate is applied. |
| shouldUseFallbackOnlyWhenNoPrimaryRailQualifies | 500 at ABSA, CARD unavailable | PAYFLEX is selected with `fallbackUsed=true`, and the reason states the fallback. |
| shouldReturnNoProviderWhenEveryRailIsUnavailable | 25000 at ABSA, all rails down | No provider and `fallbackUsed=false`. |
| shouldRejectDuplicateRoutingPriorities | Two rules with the same priority | The engine refuses to start, so no hidden tie-break exists. |
| shouldRecordHighRiskOnDecisionForLargeAmount | 60000 at ABSA | The decision carries `riskLevel=HIGH`. |
| fallbackRuleDoesNotMatchWhenCardQualifies | 500 at ABSA, CARD available | The fallback rule does not match while a primary rail qualifies. |

### Risk: `BasicRiskEvaluatorTest`

| Test | Scenario | What it confirms |
|---|---|---|
| shouldReturnHighRiskForLargeTransaction | 60000 | HIGH above the high threshold. |
| shouldReturnMediumRiskForMediumTransaction | 20000 | MEDIUM between the thresholds. |
| shouldReturnLowRiskForLowTransaction | 500 | LOW below the medium threshold. |
| shouldReturnMediumRiskAtExactlyTheMediumThreshold | 10000 | The medium threshold is inclusive. |
| shouldReturnLowRiskJustBelowTheMediumThreshold | 9999.99 | Just below the medium threshold stays LOW. |
| shouldReturnHighRiskAtExactlyTheHighThreshold | 50000 | The high threshold is inclusive. |
| shouldReturnMediumRiskJustBelowTheHighThreshold | 49999.99 | Just below the high threshold stays MEDIUM. |
| shouldRaiseRiskOneLevelWhenBankVelocityReachesLimit | Three 500 attempts at one bank within the window | The third attempt reaches the limit and LOW is raised to MEDIUM. |
| shouldNotCountAttemptOutsideVelocityWindow | Two attempts, then one 12 minutes later | Old attempts drop out of the window, so the tier stays LOW. |
| shouldCountAnAttemptExactlyAtTheWindowEdge | Attempts at 0, 60 and 600 seconds | An attempt exactly at the window edge still counts. |
| shouldUseThresholdsFromRoutingConfig | Custom thresholds of 100 and 200 | Thresholds come from `RoutingConfig`, not from hard-coded values. |

## Key Design Principles Demonstrated

### Abstraction
The `PaymentMethod` interface defines the required payment operations without exposing the implementation details of individual payment methods.

### Encapsulation
Payment-processing behaviour is contained within its respective payment classes.

### Polymorphism
Different payment implementations can be used through the same interface and checkout method.

### Open/Closed Principle
The payment architecture is designed to allow new payment implementations to be introduced without modifying the existing core checkout logic.

### Separation of Responsibilities
Order calculation, payment processing, routing, risk assessment and individual payment implementations are handled by separate classes.

## Routing Design

Routing decides which rail carries a transaction. Each transaction passes through a bank gate and then through a set of rules.

### Order of evaluation

Lower priority numbers run first. Priorities must be unique; the engine rejects duplicates when it is built, so no tie-break is hidden.

| Step | Name | Applies when | Outcome |
|---|---|---|---|
| Gate | `BANK_SUPPORT_GATE` | bank is not in `supportedBanks` | no provider, `fallbackUsed=false`, stop |
| 1 | `AMOUNT_ROUTING_RULE` | bank supported, amount > `amountThreshold`, EFT available | EFT |
| 2 | `BANK_SUPPORT_RULE` | bank supported, CARD available | CARD |
| MAX | `DEFAULT_FALLBACK_RULE` | bank supported, PAYFLEX available, no primary rail qualified | PAYFLEX, `fallbackUsed=true` |

If nothing matches for a supported bank, the decision has no provider and `fallbackUsed=false`.

### Conflict policy

When several rules match, the first match in priority order wins. The reason for the winning rule is recorded in `RouteDecision`, with the text "(first matching rule in priority order)" appended, and the rules checked are recorded in `appliedRules`. The last entry in `appliedRules` is always the winning rule.

### Configuration (`RoutingConfig`)

All routing and risk policy values live in `RoutingConfig`. No rule or evaluator holds a threshold of its own. The values below are placeholders for demonstration.

| Value | Placeholder used | Meaning |
|---|---|---|
| `amountThreshold` | 10000 | amounts strictly above this use EFT |
| `supportedBanks` | ABSA, FNB | banks that may receive a provider |
| `railProviders` | CARD and PAYFLEX on Provider A; EFT on Provider B | processor carrying each rail; a rail is available only when its processor is available |
| `mediumRiskThreshold` | 10000 | amounts at or above this are at least MEDIUM risk |
| `highRiskThreshold` | 50000 | amounts at or above this are HIGH risk |
| `velocityLimit` | 3 | attempts from one bank within the window that raise the risk tier |
| `velocityWindow` | 10 minutes | how far back attempts from one bank are counted |

### Risk tiers

Every risk level is derived from these inputs:

1. **Amount tier:** amount ≥ `highRiskThreshold` is HIGH; amount ≥ `mediumRiskThreshold` is MEDIUM; otherwise LOW.
2. **Velocity:** if the same bank has at least `velocityLimit` attempts within `velocityWindow`, counting the current attempt, the tier is raised one level and capped at HIGH.

With the placeholder values: amount ≥ 50000 is HIGH, amount ≥ 10000 is MEDIUM, otherwise LOW. If the same bank has at least 3 attempts within 10 minutes (including this one), the tier is raised one level, capped at HIGH.

The risk evaluator runs once per attempt, before the bank gate, so every attempt receives a risk level, including attempts from unsupported banks.

### Decision traces

**1. Low amount, supported bank**

Input: 500, ABSA, CARD available.
Rules checked: `BANK_SUPPORT_GATE` (pass), `AMOUNT_ROUTING_RULE` (no: 500 is not above 10000), `BANK_SUPPORT_RULE` (yes).
Result: CARD via Provider A, `fallbackUsed=false`, `riskLevel=LOW`.

**2. Unsupported bank**

Input: 25000, BANK_Z.
Rules checked: `BANK_SUPPORT_GATE` (fail). No other rule runs.
Result: no provider, `fallbackUsed=false`, reason "Bank BANK_Z is not in the supported bank set; no provider routed".

**3. Fallback**

Input: 500, ABSA, CARD on an unavailable processor, PAYFLEX available.
Rules checked: `BANK_SUPPORT_GATE` (pass), `AMOUNT_ROUTING_RULE` (no), `BANK_SUPPORT_RULE` (no: CARD unavailable), `DEFAULT_FALLBACK_RULE` (yes).
Result: PAYFLEX, `fallbackUsed=true`, reason "Bank ABSA is supported but no primary rail qualified; PAYFLEX fallback used (first matching rule in priority order)".

### Audit log

Every decision is written once to the console by `DecisionLogger`. The lines below are copied from the test and application runs.

```text
[ROUTING_DECISION] amount=500, bank=ABSA, risk=LOW, provider=CARD, fallback=false, reason=Bank ABSA is supported and CARD rail is available (first matching rule in priority order), rules=[BANK_SUPPORT_GATE, AMOUNT_ROUTING_RULE, BANK_SUPPORT_RULE]
[ROUTING_DECISION] amount=25000, bank=BANK_Z, risk=MEDIUM, provider=null, fallback=false, reason=Bank BANK_Z is not in the supported bank set; no provider routed, rules=[BANK_SUPPORT_GATE]
```

### WALLET is not routed

`PaymentProvider.WALLET` exists, but routing never selects it. No rule chooses it, and `RoutingConfig.defaultConfig()` does not map it to a processor. Because an unmapped rail is never available, a wallet route would never qualify.

This is a scope decision. The brief asks for routing between the card, EFT and Payflex rails, and wallet payments are handled only by the checkout flow and the `WalletPayment` tests. To route wallet payments in future, add a rule with its own priority, map `WALLET` to a processor in `railProviders`, and add a decision trace for it.

### Trade-offs

**Fallback checks primary eligibility itself.** `FallbackRule.matches()` only selects PAYFLEX when no primary rail qualifies. It repeats the CARD and EFT conditions from `BankSupportRule` and `AmountRoutingRule` in a private helper (`primaryRailQualifies`). This means fallback stays correct even if the rule order is changed, instead of relying only on priority.

The qualifying checks live in one place: `RoutingConfig.isPrimaryRailQualified`, built from `isCardQualified` and `isEftQualified`. Each rule and `FallbackRule` call these methods, so the amount threshold and rail availability are defined once. A new primary rail means adding it to `isPrimaryRailQualified`, not editing `FallbackRule`. The methods live on `RoutingConfig` rather than in a separate class, because the brief limits the structure to the provided packages.

## Limitations

This project is a demonstration of a unified payment architecture.

All payment implementations currently simulate payment outcomes. No real banking transactions, payment gateway integrations or external financial services are connected.

The routing engine is not yet connected to the checkout flow. It is exercised by unit tests.

Future enhancements include integration with real payment gateway APIs, additional payment methods, persistent order and payment records, transaction history, and a graphical interface for customers.

## Conclusion

PayNest demonstrates how interfaces, abstraction and polymorphism can be used to build a flexible and maintainable checkout system.

By introducing a common payment interface, the application allows different payment methods to operate through one generic checkout process. The routing and risk layer shows how policy can be kept in configuration, decided by explicit rules, and recorded for audit.

The successful execution of all 32 JUnit tests confirms that the implemented functionality works as expected.

---

**Project:** PayNest – Unified Checkout Across Payment Rails
**Language:** Java 21
**Build Tool:** Maven
**Testing Framework:** JUnit 5
**Status:** Successfully built and tested
**Author:** Claudelle Francis
