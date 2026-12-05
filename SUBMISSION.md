# Yubi Engineering Campus Challenge – Problem 1

## 1. Approach and Architecture

The solution is designed as a modular bond pricing engine using Java 21 and Maven. Responsibilities are separated into dedicated components for bond modelling, market data, financial conventions, cash-flow generation, pricing, validation, and demand projection.

The `BondPricingEngine` acts as the central pricing component. It uses the `CashFlowScheduleGenerator`, `DayCountCalculator`, and `DiscountFactorCalculator` to calculate bond valuations.

The implementation supports both fixed-yield pricing and yield curve-based pricing. A separate batch service allows multiple bonds to be priced while preserving the input order.

## 2. Financial Conventions and Assumptions

The engine supports the following day-count conventions:

- Actual/360
- Actual/365
- Actual/Actual (ISDA)
- 30/360 (US/NASD)

Coupon frequencies supported are annual, semi-annual, quarterly, and monthly.

Coupon amounts are calculated using the face value, coupon rate, and applicable year fraction. Principal is repaid at maturity.

For yield curve-based pricing, linear interpolation is used between tenor nodes, with flat extrapolation outside the available range.

The discount factor uses nominal annual yield compounded at the coupon frequency. Accrued interest is calculated using the applicable day-count convention.

Irregular coupon periods, configurable stub conventions, business-day adjustments, and holiday calendars are outside the current implementation scope.

## 3. Precision and Validation

Financial calculations use `BigDecimal` instead of relying on binary floating-point arithmetic. `BigDecimalMath` is used for fractional power calculations in discounting.

Intermediate calculations use defined precision and rounding policies. Final pricing values are rounded to 12 decimal places using HALF_EVEN rounding.

Bond validation checks positive face value, non-negative coupon rate, valid dates, and the presence of required conventions.

## 4. Testing Strategy

The project includes unit tests for day-count calculations, cash-flow generation, yield curve interpolation, discount factors, bond pricing, batch processing, and price elasticity.

Financial invariants are also tested, including:

- Bond prices decrease when yields increase, all else equal.
- Bond prices increase when coupon rates increase, all else equal.
- Doubling face value approximately doubles the bond price.
- A zero yield produces a discount factor of one.
- Negative yields can produce discount factors greater than one.

The complete test suite passed with 50 tests during development.

## 5. Performance Benchmarking

JMH was used to benchmark single-bond pricing and batch pricing.

Recorded average execution times from the benchmark run:

| Operation | Average Time |
|---|---:|
| Single bond | 0.053 ms |
| Batch of 100 bonds | 5.538 ms |
| Batch of 1,000 bonds | 54.937 ms |

The measurements indicate approximately linear scaling across the tested batch sizes. These are baseline measurements and have not been independently validated across different hardware configurations.

## 6. AI Assistance Audit Log

AI assistance was used during development for implementation guidance, debugging, test-case design, code review, and performance analysis.

**Example 1 – Intermediate Precision in Coupon Calculations:**

During cash-flow schedule testing, an assertion failed because the calculated coupon amount was `39.671232876720` instead of the expected `39.671232876712`. Investigation revealed that the day-count calculator was rounding intermediate year fractions to 12 decimal places too early. The calculation was corrected to retain 18 decimal places internally while keeping the final coupon amount rounded to 12 decimal places. All four cash-flow schedule tests passed after the correction.

**Example 2 – Discount Factor Precision:**

An initial discount-factor implementation used `StrictMath.pow`, which relies on binary floating-point arithmetic. This was inconsistent with the precision requirements of financial calculations. The implementation was replaced with `BigDecimalMath.pow` through a dedicated `DiscountFactorCalculator`, allowing discount factors to be calculated using decimal arithmetic.

AI-generated suggestions were reviewed against financial formulas, implementation behaviour, and automated test results rather than being accepted without verification.

## 7. Future Improvements

Potential improvements include configurable stub periods, maturity-anchored schedules, business-day conventions, holiday calendars, more advanced yield curve interpolation, and further performance optimization.