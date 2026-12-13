# PayNest – Unified Checkout Across Payment Rails

## Project Overview

PayNest is a Java-based checkout application that demonstrates how a single order can be processed through multiple payment methods using object-oriented programming principles.

The project implements a unified payment system using **interfaces and polymorphism**, allowing customers to complete an order using different payment rails without changing the underlying order calculation or checkout logic.

The application builds on the existing order management functionality and introduces a flexible payment architecture that can accommodate additional payment methods with minimal changes to the existing code.

## Project Objectives

The main objectives of this project are to:

- Implement a common payment interface.
- Support multiple payment methods through a unified checkout process.
- Apply polymorphism to process payments without depending on specific payment implementations.
- Calculate the order grand total using existing order and order-item calculations.
- Handle successful and unsuccessful payment outcomes.
- Demonstrate the flexibility of the system by allowing new payment methods to be added without modifying the core checkout logic.
- Use JUnit 5 to test payment processing and order calculations.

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
    |               |__ config/
    |               |   └── RoutingConfig.java
    |               |
    │               ├── domain/
    │               │   ├── Customer.java
    │               │   ├── Order.java
    │               │   ├── OrderItem.java
    │               │   └── Product.java
    |               |   └── Transaction.java
    │               │
    │               ├── payment/
    │               │   ├── CardPayment.java
    │               │   ├── EftPayment.java
    │               │   ├── PayflexPayment.java
    │               │   ├── PaymentMethod.java
    │               │   ├── PaymentProcessor.java
    │               │   └── WalletPayment.java
    |               |
    |               ├── providers/
    │               │   ├── BasePaymentProvider.java
    |               |   ├── PaymentProvider.java
    │               │   ├── ProviderA.java
    │               │   └── ProviderB.java
    |               |
    |               ├── risk/
    │               │   ├── BasicRiskEvaluator.java
    |               |   ├── RiskEvaluator.java
    │               │   └── RiskLevel.java
    |               |
    |               ├── routing/
    │               │   ├── DecisionLogger.java
    |               |   ├── DefaultRoutingEngine.java
    │               │   ├── RouteDecision.java
    |               |   └── RoutingEngine.java
    |               |
    |               ├── rules/
    │               │   ├── AbstractRoutingRule.java
    |               |   ├── AmountRoutingRule.java
    │               │   ├── BankSupportRule.java
    |               |   ├── FallbackRule.java
    |               |   └── RoutingRule.java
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

The same checkout method works with both implementations.

This approach reduces code duplication, improves maintainability and makes the application easier to extend.

## Adding a New Payment Method

The application is designed to support additional payment methods without modifying the existing order calculation or checkout architecture.

For example, a new Payflex payment implementation can be introduced by creating a class that implements `PaymentMethod`.

The Payflex payment will decline when there are insufficient funds in the credit balance.

```java
public class PayflexPayment implements PaymentMethod {

    private final BigDecimal availableCredit;

    public PayflexPayment(double availableCredit) {
        this.availableCredit = toMoney(availableCredit);
    }

    @Override
    public String getPaymentType() {
        return "PAYFLEX";
    }

     @Override
        public boolean processPayment(double amount) {

            BigDecimal payment = toMoney(amount);

            System.out.println(label() + " Processing Payflex Payment of R" + payment.toPlainString());

            if (payment.compareTo(availableCredit) > 0) {
                System.out.println(label() + " Payment Failed: Insufficient Credit");

                return false;
            }

            System.out.println(label() + " Payment Successful ");
            return true;
        }

        private static BigDecimal toMoney(double value) {
            return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP);
        }
}
```

The new implementation can then be selected in the application without changing the existing order calculation or generic payment processor.

## Getting Started

### Prerequisites

Before running the application, ensure that you have installed:

- Java Development Kit (JDK) 21 or later.
- Apache Maven.
- Visual Studio Code or another Java-compatible IDE.
- Git (optional, for cloning the repository).

### Clone the Repository

```bash
git clone <https://github.com/Umuzi-skillslab/merchant-order-desk-and-catalogue-engine-claudellefrancis.git>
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
| OrderTest | Verifies that the grand total is calculated correctly. |
| PaymentMethodTest | Tests card payments, wallet payments, payment amount handling and unsuccessful payments. |
| OrderServiceTest | Tests the existing order service functionality. |

### Test Results

The project successfully passed all 26 unit tests.

```text
Tests run: 26
Failures: 0
Errors: 0
Skipped: 0

BUILD SUCCESS
```

The tests confirm that:

- Order totals are calculated correctly.
- Card payments are processed successfully.
- Wallet payments are processed successfully.
- The correct order grand total is passed to the payment method.
- Failed payments are handled correctly.
- Existing order service functionality continues to work.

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
Order calculation, payment processing and individual payment implementations are handled by separate classes.

## Future Enhancements

Possible improvements for future versions include:

- Integration with real payment gateway APIs.
- Additional payment methods.
- Improved payment validation and exception handling.
- Persistent order and payment records using a database.
- Transaction tracking and payment history.
- A graphical user interface for customers.
- More comprehensive automated testing.

#### WALLET is not routed

`PaymentProvider.WALLET` exists, but routing never selects it. No rule chooses it, and `RoutingConfig.defaultConfig()` does not map it to a processor. Because an unmapped rail is never available, a wallet route would never qualify.

This is a scope decision. The brief asks for routing between the card, EFT and Payflex rails, and wallet payments are handled only by the checkout flow and the `WalletPayment` tests. To route wallet payments in future, add a rule with its own priority, map `WALLET` to a processor in `railProviders`, and add a decision trace for it.

#### Trade-offs

**Fallback checks primary eligibility itself.** `FallbackRule.matches()` only selects PAYFLEX when no primary rail qualifies. It repeats the CARD and EFT conditions from `BankSupportRule` and `AmountRoutingRule` in a private helper (`primaryRailQualifies`). This means fallback stays correct even if the rule order is changed, instead of relying only on priority.

The cost is that the amount threshold is now checked in two places. If the EFT rule changes, `FallbackRule` must change with it. This was accepted to keep each rule self-contained and avoid adding new classes. If a third processor is added, the qualifying checks should move into one shared method on `RoutingConfig` or on the rules.

### Order of evaluation

Lower priority numbers run first. Priorities must be unique; the engine rejects duplicates when it is built, so no tie-break is hidden.

| Step | Name | Applies when | Outcome |
|---|---|---|---|
| Gate | `BANK_SUPPORT_GATE` | bank is not in `supportedBanks` | no provider, `fallbackUsed=false`, stop |
| 1 | `AMOUNT_ROUTING_RULE` | bank supported, amount > `amountThreshold`, EFT available | EFT |
| 2 | `BANK_SUPPORT_RULE` | bank supported, CARD available | CARD |
| MAX | `DEFAULT_FALLBACK_RULE` | bank supported, PAYFLEX available, no primary rail qualified | PAYFLEX, `fallbackUsed=true` |

If nothing matches for a supported bank, the decision has no provider and `fallbackUsed=false`.

### Configuration (`RoutingConfig`)

| Value | Placeholder used | Meaning |
|---|---|---|
| `amountThreshold` | 10000 | amounts strictly above this use EFT |
| `supportedBanks` | ABSA, FNB | banks that may receive a provider |
| `railProviders` | CARD and PAYFLEX on Provider A; EFT on Provider B | processor carrying each rail; a rail is available only when its processor is available |

Risk tiers (`BasicRiskEvaluator`): amount ≥ 50000 is HIGH, amount ≥ 10000 is MEDIUM, otherwise LOW. If the same bank has at least 3 attempts within 10 minutes (including this one), the tier is raised one level, capped at HIGH.

### Decision traces

**1. Low amount, supported bank**

Input: 500, ABSA, CARD available.
Rules checked: `BANK_SUPPORT_GATE` (pass), `AMOUNT_ROUTING_RULE` (no: 500 is not above 10000), `BANK_SUPPORT_RULE` (yes).
Result: CARD via Provider A, `fallbackUsed=false`.

**2. Unsupported bank**

Input: 25000, BANK_Z.
Rules checked: `BANK_SUPPORT_GATE` (fail).
Result: no provider, `fallbackUsed=false`, reason "Bank BANK_Z is not in the supported bank set; no provider routed".

**3. Fallback**

Input: 500, ABSA, CARD on an unavailable processor, PAYFLEX available.
Rules checked: `BANK_SUPPORT_GATE` (pass), `AMOUNT_ROUTING_RULE` (no), `BANK_SUPPORT_RULE` (no: CARD unavailable), `DEFAULT_FALLBACK_RULE` (yes).
Result: PAYFLEX, `fallbackUsed=true`, reason "Bank ABSA is supported but no primary rail qualified; PAYFLEX fallback used".

### Running the routing tests

[ROUTING_DECISION] amount=500, bank=ABSA, risk=LOW, provider=CARD, fallback=false, reason=Bank ABSA is supported and CARD rail is available, rules=[BANK_SUPPORT_GATE, AMOUNT_ROUTING_RULE, BANK_SUPPORT_RULE].

The routing tests are in PaymentMethodTest and the risk tests are in OrderTest.

## Limitations

This project is a demonstration of a unified payment architecture.

All payment implementations currently simulate payment outcomes. No real banking transactions, payment gateway integrations or external financial services are connected.

The routing engine is used just by tests.

## Conclusion

PayNest demonstrates how interfaces, abstraction and polymorphism can be used to build a flexible and maintainable checkout system.

By introducing a common payment interface, the application allows different payment methods to operate through one generic checkout process.

This design reduces dependency on individual payment implementations and makes it easier to introduce new payment options without changing the existing order calculation and payment-processing structure.

The successful execution of all twenty-three JUnit tests confirms that the implemented functionality works as expected.

---

**Project:** PayNest – Unified Checkout Across Payment Rails
**Language:** Java 21
**Build Tool:** Maven
**Testing Framework:** JUnit 5
**Status:** Successfully built and tested
**Author:** Claudelle Francis
