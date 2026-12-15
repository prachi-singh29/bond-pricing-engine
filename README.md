# High-Precision Bond Pricing Engine

A Java 21 bond valuation engine built with Spring Boot, providing REST APIs for fixed-yield and yield-curve-based bond pricing.

The application calculates dirty price, accrued interest, and clean price using high-precision decimal arithmetic, configurable financial conventions, cash-flow schedules, and yield curve discounting.

It includes single-bond and batch-pricing operations, request validation, structured API error responses, automated testing, and Docker support.

## Features

- **Bond Modelling:** Configurable face value, coupon rate, issue date, maturity date, coupon frequency, and day-count convention.
- **Day-Count Conventions:** Actual/360, Actual/365, Actual/Actual (ISDA), and 30/360 (US/NASD).
- **Cash-Flow Generation:** Generates coupon schedules and principal repayment at maturity.
- **Bond Pricing:** Calculates dirty price, accrued interest, and clean price.
- **Yield Curve Support:** Supports multiple yield curve nodes with linear interpolation and flat extrapolation.
- **Precision Arithmetic:** Uses `BigDecimal` and `BigDecimalMath` for high-precision financial calculations.
- **Batch Processing:** Prices multiple bonds using fixed yields or yield curves while preserving request order.
- **REST API:** Exposes four HTTP POST endpoints for single and batch pricing.
- **Input Validation:** Validates request fields, numerical constraints, and yield curve inputs.
- **Exception Handling:** Returns structured error responses for invalid and malformed requests.
- **Price Elasticity:** Includes a demand projection module for price elasticity calculations.
- **Automated Testing:** Includes unit tests, API tests, and financial invariant tests.
- **Docker Support:** Uses a multi-stage Docker build with Java 21.
- **Performance Benchmarking:** Uses JMH to benchmark single-bond and batch-pricing operations.

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Core implementation |
| Spring Boot 4.1.3 | REST API and dependency injection |
| Spring MVC | HTTP request handling |
| Maven | Build and dependency management |
| BigDecimal | Precision financial arithmetic |
| BigDecimalMath | High-precision mathematical operations |
| Jakarta Bean Validation | Request validation |
| JUnit 5 | Automated testing |
| Mockito | API and service testing |
| JMH 1.37 | Performance benchmarking |
| Docker | Containerization |

## Project Architecture

```text
bond-pricing-engine/
├── src/
│   ├── main/
│   │   ├── java/com/prachi/bondpricing/
│   │   │   ├── api/
│   │   │   │   └── dto/
│   │   │   ├── config/
│   │   │   ├── conventions/
│   │   │   ├── demand/
│   │   │   ├── market/
│   │   │   ├── model/
│   │   │   ├── pricing/
│   │   │   ├── schedule/
│   │   │   └── validation/
│   │   └── resources/
│   └── test/
│       └── java/com/prachi/bondpricing/
│           ├── api/
│           ├── benchmark/
│           ├── conventions/
│           ├── demand/
│           ├── market/
│           ├── pricing/
│           └── schedule/
├── pom.xml
├── mvnw
├── mvnw.cmd
├── Dockerfile
└── README.md
```

## REST API

Base URL:

```text
http://localhost:8080/api/v1/pricing
```

All pricing endpoints accept JSON requests and return JSON responses.

### 1. Fixed-Yield Bond Pricing

**Endpoint**

```http
POST /api/v1/pricing
```

Calculates the price of a bond using a single annual market yield.

**Request**

```json
{
  "faceValue": 1000.00,
  "couponRate": 0.08,
  "issueDate": "2025-01-01",
  "maturityDate": "2027-01-01",
  "couponFrequency": "SEMI_ANNUAL",
  "dayCountConvention": "ACTUAL_365",
  "annualYield": 0.06,
  "valuationDate": "2025-04-01"
}
```

**Response**

```json
{
  "dirtyPrice": 1052.400618695609,
  "accruedInterest": 19.726027397260,
  "cleanPrice": 1032.674591298349
}
```

### 2. Yield-Curve-Based Bond Pricing

**Endpoint**

```http
POST /api/v1/pricing/yield-curve
```

Calculates bond prices using a yield curve containing multiple tenor and yield nodes.

**Request**

```json
{
  "faceValue": 1000.00,
  "couponRate": 0.08,
  "issueDate": "2025-01-01",
  "maturityDate": "2027-01-01",
  "couponFrequency": "SEMI_ANNUAL",
  "dayCountConvention": "ACTUAL_365",
  "valuationDate": "2025-04-01",
  "yieldCurve": [
    {
      "tenorYears": 0.5,
      "annualYield": 0.045
    },
    {
      "tenorYears": 1.0,
      "annualYield": 0.05
    },
    {
      "tenorYears": 2.0,
      "annualYield": 0.055
    },
    {
      "tenorYears": 3.0,
      "annualYield": 0.06
    }
  ]
}
```

**Response**

```json
{
  "dirtyPrice": 1063.311652576408,
  "accruedInterest": 19.726027397260,
  "cleanPrice": 1043.585625179148
}
```

### 3. Fixed-Yield Batch Pricing

**Endpoint**

```http
POST /api/v1/pricing/batch
```

Accepts multiple fixed-yield bond pricing requests and returns an array of pricing results in the same order as the input requests.

**Request structure**

```json
{
  "requests": [
    {
      "faceValue": 1000.00,
      "couponRate": 0.08,
      "issueDate": "2025-01-01",
      "maturityDate": "2027-01-01",
      "couponFrequency": "SEMI_ANNUAL",
      "dayCountConvention": "ACTUAL_365",
      "annualYield": 0.06,
      "valuationDate": "2025-04-01"
    },
    {
      "faceValue": 2000.00,
      "couponRate": 0.07,
      "issueDate": "2025-01-01",
      "maturityDate": "2027-01-01",
      "couponFrequency": "SEMI_ANNUAL",
      "dayCountConvention": "ACTUAL_365",
      "annualYield": 0.06,
      "valuationDate": "2025-04-01"
    }
  ]
}
```

### 4. Yield-Curve Batch Pricing

**Endpoint**

```http
POST /api/v1/pricing/batch/yield-curve
```

Accepts multiple bond pricing requests, each with its own yield curve.

The response is an array of `PricingResult` objects corresponding to the input order.

### Error Handling

The API returns structured JSON errors for invalid requests.

Example validation error:

```json
{
  "status": 400,
  "error": "Validation Failed",
  "message": "Request validation failed",
  "details": {
    "faceValue": "Face value must be greater than zero"
  }
}
```

Validation messages depend on the specific invalid field.

Supported error handling includes:

- Missing required fields.
- Invalid numerical values.
- Invalid enum values.
- Invalid or unordered yield curve nodes.
- Malformed JSON requests.
- Invalid bond configurations.

## Pricing Methodology

The bond pricing engine calculates the present value of future cash flows using high-precision decimal arithmetic. It supports fixed-yield and yield-curve-based discounting and calculates dirty price, accrued interest, and clean price.

### 1. Cash-Flow Generation

Coupon periods are generated based on the bond's coupon frequency. Each coupon payment is calculated using the face value, annual coupon rate, and year fraction for the corresponding accrual period.

The coupon amount for each period is:

$$
C = F \times c \times \alpha
$$

Where:

- $(C)$ = coupon amount for the period
- $(F)$ = face value of the bond
- $(c)$ = annual coupon rate
- $(\alpha)$ = year fraction for the accrual period, calculated using the selected day-count convention

The principal amount is repaid along with the final coupon payment at maturity.

### 2. Discounting

Future cash flows are discounted to their present value using the annual market yield and coupon frequency.

The discount factor is calculated as:

$$
DF(t) = \left(1+\frac{y}{m}\right)^{-mt}
$$

Where:

- $(DF(t))$ = discount factor for the remaining tenor
- $(y)$ = annual market yield
- $(m)$ = coupon payments per year
- $(t)$ = remaining tenor in years

The present value of each future cash flow is calculated by multiplying the cash flow by its corresponding discount factor.

The dirty price is the sum of the present values of all future cash flows:

$$
P_{\text{dirty}} = \sum_{i=1}^{n} CF_i \times DF(t_i)
$$

Where:

- $(P_{\text{dirty}})$ = dirty price of the bond
- $(CF_i)$ = coupon and/or principal cash flow at payment date $(i)$
- $(DF(t_i))$ = discount factor corresponding to the remaining tenor $(t_i)$
- $(n)$ = number of future cash flows

### 3. Accrued Interest

Accrued interest represents the coupon interest accumulated from the beginning of the current coupon period up to the valuation date.

It is calculated using the face value, annual coupon rate, and accrued year fraction determined by the selected day-count convention.

$$
AI = F \times c \times \alpha_{\text{accrued}}
$$

Where:

- $(AI)$ = accrued interest
- $(F)$ = face value of the bond
- $(c)$ = annual coupon rate
- $(\alpha_{\text{accrued}})$ = accrued year fraction from the beginning of the current coupon period to the valuation date

### 4. Clean and Dirty Price

The dirty price includes accrued interest, whereas the clean price excludes it.

The clean price is calculated as:

$$
P_{\text{clean}} = P_{\text{dirty}} - AI
$$

Where:

- $(P_{\text{clean}})$ = clean price of the bond
- $(P_{\text{dirty}})$ = dirty price of the bond
- \(AI\) = accrued interest

The pricing engine returns three values:

- Dirty price
- Accrued interest
- Clean price

### 5. Yield Curve Interpolation

For yield-curve-based pricing, the engine uses linear interpolation between available tenor nodes to estimate the annual yield for a given remaining tenor.

The interpolation formula is:

$$
y(t) = y_1 + \frac{t-t_1}{t_2-t_1}(y_2-y_1)
$$

Where:

- $(y(t))$ = interpolated annual yield at tenor \(t\)
- $(t)$ = target tenor
- $(t_1, t_2)$ = adjacent yield curve tenor nodes
- $(y_1, y_2)$ = annual yields corresponding to those nodes

For tenors outside the available curve range, the engine uses flat extrapolation, applying the yield of the nearest endpoint node.

### 6. Precision Arithmetic

Financial calculations use Java's `BigDecimal` and the `BigDecimalMath` library to avoid the precision limitations associated with binary floating-point arithmetic.

The engine uses `MathContext.DECIMAL128` for high-precision calculations and applies a final scale of 12 decimal places using the `HALF_EVEN` rounding mode for pricing results.

This approach helps maintain numerical consistency across cash-flow generation, discount factor calculations, and bond valuation.
## Getting Started

### Prerequisites

- Java 21 or later
- Git
- Docker (optional)

Maven is not required separately because the repository includes the Maven Wrapper.

### Clone the Repository

```bash
git clone https://github.com/prachi-singh29/bond-pricing-engine.git

cd bond-pricing-engine
```

### Build the Project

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

The current test suite contains **63 passing tests**, covering:

- API request validation and HTTP responses
- Day-count calculations
- Cash-flow schedule generation
- Yield curve interpolation
- Discount factor calculations
- Fixed-yield bond pricing
- Yield-curve-based pricing
- Batch processing
- Financial invariants

Latest verified result: 63 tests passed, with zero failures, errors, or skipped tests.

## Running the Application

### Run Locally

```bash
./mvnw spring-boot:run
```

The REST API will be available at:

```text
http://localhost:8080
```

### Run Using Docker

Build the image:

```bash
docker build -t bond-pricing-engine .
```

Run the container:

```bash
docker run --rm --name bond-pricing-engine \
-p 8080:8080 bond-pricing-engine
```

The application listens on port 8080 by default and supports the `PORT` environment variable.

### Test the API

```bash
curl -X POST http://localhost:8080/api/v1/pricing \
-H "Content-Type: application/json" \
-d '{
  "faceValue": 1000.00,
  "couponRate": 0.08,
  "issueDate": "2025-01-01",
  "maturityDate": "2027-01-01",
  "couponFrequency": "SEMI_ANNUAL",
  "dayCountConvention": "ACTUAL_365",
  "annualYield": 0.06,
  "valuationDate": "2025-04-01"
}'
```

## Performance Benchmarking

The project uses JMH 1.37 to benchmark:

- Single-bond pricing
- Batch pricing of 100 bonds
- Batch pricing of 1,000 bonds

### Benchmark Results

| Benchmark | Run 1 | Run 2 |
|---|---:|---:|
| Single bond | 0.054 ms | 0.053 ms |
| Batch of 100 bonds | 5.176 ms | 5.538 ms |
| Batch of 1,000 bonds | 54.484 ms | 54.937 ms |

These are baseline measurements from a limited number of benchmark iterations. Actual performance may vary depending on hardware, JVM configuration, and system load.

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

## Testing and Financial Validation

The project includes tests for individual components, API behaviour, and pricing calculations.

Financial invariants tested include:

- Higher yields should result in lower bond prices, all else equal.
- Higher coupon rates should result in higher bond prices, all else equal.
- Doubling face value should approximately double the bond price.
- A zero yield should produce a discount factor of one.
- Negative yields can produce discount factors greater than one.

## Current Implementation Scope and Limitations

The current implementation provides a foundation for bond valuation with the following assumptions and limitations:

- Coupon schedules are generated forward from the issue date.
- Irregular coupon periods and configurable stub conventions are not yet supported.
- Payment dates currently match accrual period end dates.
- Business-day adjustments and holiday calendars are not implemented.
- Yield curve interpolation is linear, with flat extrapolation.
- Discounting uses nominal annual yields compounded at the coupon frequency.
- Batch pricing is currently sequential.
- The API does not yet include authentication or authorization.

These areas provide opportunities for further development toward more comprehensive financial pricing functionality.

## Author

**Prachi Singh**

GitHub: https://github.com/prachi-singh29
