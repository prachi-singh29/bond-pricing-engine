# High-Precision Bond Pricing Engine

A Java-based bond pricing engine designed to calculate bond valuations using precise decimal arithmetic, configurable financial conventions, cash-flow schedules, and yield curve-based discounting.

The project focuses on pricing accuracy, modular design, input validation, batch processing, and performance benchmarking.

## Features

- **Bond Modelling:** Supports configurable face value, coupon rate, issue date, maturity date, coupon frequency, and day-count convention.
- **Day-Count Conventions:** Implements Actual/360, Actual/365, Actual/Actual (ISDA), and 30/360 (US/NASD).
- **Cash-Flow Generation:** Generates coupon payment schedules and principal repayment at maturity.
- **Bond Pricing:** Calculates dirty price, accrued interest, and clean price.
- **Yield Curve Support:** Supports multiple yield curve nodes with linear interpolation and flat extrapolation.
- **Precision Arithmetic:** Uses `BigDecimal` and `BigDecimalMath` to reduce floating-point precision errors in financial calculations.
- **Batch Processing:** Supports pricing multiple bonds using fixed yields or yield curves.
- **Price Elasticity:** Includes a demand projection module for price elasticity calculations.
- **Input Validation:** Validates bond details and rejects invalid pricing inputs.
- **Automated Testing:** Includes unit tests and financial invariant tests.
- **Performance Benchmarking:** Uses JMH to measure single-bond and batch-pricing performance.

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Core implementation |
| Spring Boot 4.1.3 | Project framework |
| Maven | Dependency and build management |
| BigDecimal | Precision financial arithmetic |
| BigDecimalMath | High-precision power calculations |
| JUnit 5 | Unit and integration testing |
| JMH 1.37 | Performance benchmarking |

## Project Structure

```text
bond-pricing-engine/
│
├── src/
│   ├── main/
│   │   ├── java/com/yubi/bondpricing/
│   │   │   ├── conventions/
│   │   │   │   └── DayCountCalculator.java
│   │   │   │
│   │   │   ├── demand/
│   │   │   │   ├── DemandProjection.java
│   │   │   │   ├── DemandRequest.java
│   │   │   │   └── PriceElasticityCalculator.java
│   │   │   │
│   │   │   ├── market/
│   │   │   │   ├── MarketData.java
│   │   │   │   ├── YieldCurve.java
│   │   │   │   └── YieldCurveNode.java
│   │   │   │
│   │   │   ├── model/
│   │   │   │   ├── Bond.java
│   │   │   │   ├── CouponFrequency.java
│   │   │   │   └── DayCountConvention.java
│   │   │   │
│   │   │   ├── pricing/
│   │   │   │   ├── BondPricingEngine.java
│   │   │   │   ├── BondPricingBatchService.java
│   │   │   │   ├── DiscountFactorCalculator.java
│   │   │   │   └── PricingResult.java
│   │   │   │
│   │   │   ├── schedule/
│   │   │   │   ├── CashFlow.java
│   │   │   │   └── CashFlowScheduleGenerator.java
│   │   │   │
│   │   │   └── validation/
│   │   │       ├── BondValidator.java
│   │   │       └── InvalidBondException.java
│   │   │
│   │   └── resources/
│   │
│   └── test/
│       └── java/com/yubi/bondpricing/
│           ├── benchmark/
│           ├── conventions/
│           ├── demand/
│           ├── market/
│           ├── pricing/
│           └── schedule/
│
├── pom.xml
├── mvnw
├── mvnw.cmd
└── README.md
```

## Pricing Methodology

### 1. Cash-Flow Generation

The schedule generator creates coupon periods based on the bond's coupon frequency.

For each coupon period, the coupon amount is calculated as:

$$
\text{Coupon Amount} = \text{Face Value} \times \text{Coupon Rate} \times \text{Year Fraction}
$$

The principal amount is repaid at maturity.

### 2. Discounting

Future cash flows are discounted using the annual yield and coupon frequency.

$$
DF = \left(1 + \frac{y}{m}\right)^{-mt}
$$

Where:

- \(y\) = annual yield
- \(m\) = coupon payments per year
- \(t\) = remaining tenor in years

The present value of future cash flows is:

$$
\text{Dirty Price} = \sum_{i=1}^{n} CF_i \times DF_i
$$

### 3. Clean and Dirty Price

Accrued interest is calculated using the applicable day-count convention.

$$
\text{Clean Price} = \text{Dirty Price} - \text{Accrued Interest}
$$

The pricing engine returns:

- Dirty price
- Accrued interest
- Clean price

### 4. Yield Curve Interpolation

For yield curve-based pricing, the engine uses linear interpolation between available tenor nodes and flat extrapolation outside the available tenor range.

## Getting Started

### Prerequisites

- Java 21 or later
- Maven (or use the included Maven Wrapper)
- Git

### Clone the Repository

```bash
git clone https://github.com/prachi-singh29/bond-pricing-engine.git

cd bond-pricing-engine
```

### Build the Project

Using Maven Wrapper:

```bash
./mvnw clean compile
```

On Windows:

```bash
mvnw.cmd clean compile
```

### Run Tests

```bash
./mvnw clean test
```

The test suite covers day-count calculations, cash-flow generation, yield curve interpolation, discount factors, bond pricing, batch processing, and financial invariants.

## Running the Sample Application

The application includes a sample bond-pricing run that executes when the Spring Boot application starts.

### Run locally

Requirements: Java 21.

```bash
./mvnw spring-boot:run
```

### Run using Docker

Requirements: Docker.

Build the Docker image:

```bash
docker build -t bond-pricing-engine .
```

Run the application:

```bash
docker run --rm --name bond-pricing-engine -p 8080:8080 bond-pricing-engine
```

### Sample Output

```text
========================================
       YUBI BOND PRICING ENGINE
========================================
Face Value:          1000.00
Coupon Rate:         0.08
Market Yield:        0.06
Valuation Date:      2025-04-01
----------------------------------------
Dirty Price:         1052.400618695609
Accrued Interest:    19.726027397260
Clean Price:         1032.674591298349
========================================
```

The sample demonstrates dirty price calculation, accrued interest calculation, and clean price reconciliation.

## Performance Benchmarking

The project uses JMH 1.37 to benchmark:

- Single-bond pricing
- Batch pricing of 100 bonds
- Batch pricing of 1,000 bonds

The benchmark uses average execution time in milliseconds per operation.

### Benchmark Results

The following results were obtained from two benchmark runs:

| Benchmark | Run 1 | Run 2 |
|---|---:|---:|
| Single bond | 0.054 ms | 0.053 ms |
| Batch of 100 bonds | 5.176 ms | 5.538 ms |
| Batch of 1,000 bonds | 54.484 ms | 54.937 ms |

These measurements represent the average execution time per benchmark operation. Results may vary depending on hardware, JVM configuration, and system load.

### Running Benchmarks

Compile the test classes and generate the test dependency classpath:

```bash
./mvnw test-compile dependency:build-classpath \
-Dmdep.includeScope=test \
-Dmdep.outputFile=target/test-classpath.txt
```

Run the JMH benchmark:

```bash
java -cp "target/test-classes:target/classes:$(cat target/test-classpath.txt)" \
org.openjdk.jmh.Main BondPricingBenchmark
```

## Current Implementation Scope and Limitations

The current implementation provides a foundation for bond valuation with the following assumptions and limitations:

- Coupon schedules are generated forward from the issue date.
- Irregular coupon periods and configurable stub conventions are not yet supported.
- Payment dates currently match accrual period end dates.
- Business-day adjustments and holiday calendars are not implemented.
- Yield curve interpolation is linear, with flat extrapolation.
- Discounting uses nominal annual yields compounded at the coupon frequency.

These areas can be extended to support more complex market conventions and production-grade bond pricing requirements.

## Testing and Validation

The project includes tests for both individual components and pricing behaviour.

Financial invariants tested include:

- Higher yields should result in lower bond prices, all else equal.
- Higher coupon rates should result in higher bond prices, all else equal.
- Doubling face value should approximately double the bond price.
- A zero yield should produce a discount factor of one.
- Negative yields can produce discount factors greater than one.

## Author

**Prachi Singh**

GitHub: [prachi-singh29](https://github.com/prachi-singh29)

---

*Developed as part of the Yubi Engineering Campus Challenge.*