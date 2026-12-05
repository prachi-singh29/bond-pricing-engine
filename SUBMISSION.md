# Yubi Engineering Campus Challenge – Problem 1: High-Precision Bond Pricing Engine

**Candidate Name:** Prachi Singh

**Institution & Roll Identifier:** VIT Bhopal University | 23BCE11342

**GitHub Repository Link:** https://github.com/prachi-singh29/bond-pricing-engine

**Target Commit Hash:** 6d338d822dd9e591c94616dec63356f153beb863

## 1. Problem Definition

The objective is to build a deterministic, high-throughput bond pricing engine that supports market data, financial conventions, cash-flow schedules, day-count calculations and price elasticity of demand. The engine must produce consistent financial results while handling different bond configurations and market conditions.

## 2. Solution Approach with Use Case

A user provides bond details, market yield information and a valuation date. The engine validates the inputs, generates future cash flows, calculates discount factors and returns dirty price, accrued interest and clean price.

The system supports:
- Fixed-yield and yield-curve-based pricing.
- Single-bond and batch pricing.
- Annual, semi-annual, quarterly and monthly coupon frequencies.
- Four day-count conventions.

Linear interpolation is used for yield curve nodes, with flat extrapolation outside the available range. This provides a simple and predictable approach without introducing unnecessary model complexity.

## 3. User Interface Design

A graphical user interface is not included. The engine is implemented as a Java application with modular pricing and batch-processing components.

## 4. System Architecture & Technical Approach

The application uses Java 21 and Maven, with separate components for bond models, validation, market data, financial conventions, cash-flow generation, pricing and demand projection.

Coupon amounts are calculated as:

Coupon = Face Value × Coupon Rate × Year Fraction

The discount factor is:

DF = (1 + y/m)^(-m × t)

where y is the annual yield, m is the coupon frequency and t is the remaining time to payment in years.

Dirty price is the sum of discounted future cash flows. Clean price is calculated by subtracting accrued interest from dirty price.

BigDecimal is used for financial calculations, while BigDecimalMath handles fractional powers. Final pricing values are rounded to 12 decimal places using HALF_EVEN.

## 5. Invariants, Concurrency & Edge Conditions

The automated tests verify:
- Higher yields produce lower bond prices, all else equal.
- Higher coupon rates produce higher prices, all else equal.
- Doubling face value approximately doubles the price.
- Zero yield produces a discount factor of one.
- Negative yields can produce discount factors greater than one.
- Invalid bond inputs and invalid yield curve nodes are rejected.
- Batch pricing preserves input order.

The current batch service processes requests sequentially. Concurrent batch execution and explicit performance guarantees under concurrent workloads are not implemented.

The implementation does not currently support configurable stub periods, business-day adjustments or holiday calendars.

The complete test suite passed 50 tests during development.

## 6. Empirical Benchmarks & Performance Metrics

JMH 1.37 was used to benchmark pricing operations.

| Operation | Average execution time |
|---|---:|
| Single bond | 0.053 ms |
| Batch of 100 bonds | 5.538 ms |
| Batch of 1,000 bonds | 54.937 ms |

**Benchmark environment:** Apple Silicon MacBook Air M5, Java 21, one JMH fork, two warm-up iterations and three measurement iterations.

The results indicate approximately linear scaling across the tested batch sizes. These are baseline measurements from one machine, not statistically validated cross-platform performance guarantees.

## 7. Trade-Off Analysis & Scalability Limits

BigDecimal and BigDecimalMath were chosen to improve decimal precision and deterministic financial calculations, at the cost of additional computation compared with primitive floating-point arithmetic.

The current sequential batch implementation preserves ordering and has straightforward execution behaviour. At 10× workload, repeated discount-factor calculations, cash-flow object allocation and sequential processing are potential bottlenecks.

Potential improvements include profiling, controlled parallel batch processing, reducing unnecessary object allocation and caching reusable immutable calculations where appropriate.

## 8. AI Assistance Audit Log

**AI tool used:** OpenAI ChatGPT (GPT-6).

AI assistance was used for implementation guidance, debugging, test design, code review and performance analysis. Suggestions were checked against financial formulas and automated test results.

**Example 1 – Intermediate precision:** A cash-flow test produced 39.671232876720 instead of the expected 39.671232876712. Investigation identified premature rounding of intermediate year fractions. Internal precision was increased to 18 decimal places while final coupon amounts retained 12 decimal places.

**Example 2 – Discount factor calculation:** An initial implementation used StrictMath.pow, which relies on binary floating-point arithmetic. It was replaced with BigDecimalMath.pow through a dedicated DiscountFactorCalculator to maintain decimal arithmetic.