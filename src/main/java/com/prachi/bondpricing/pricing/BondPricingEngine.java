
package com.prachi.bondpricing.pricing;

import com.prachi.bondpricing.conventions.DayCountCalculator;
import com.prachi.bondpricing.market.MarketData;
import com.prachi.bondpricing.market.YieldCurve;
import com.prachi.bondpricing.model.Bond;
import com.prachi.bondpricing.schedule.CashFlow;
import com.prachi.bondpricing.schedule.CashFlowScheduleGenerator;
import com.prachi.bondpricing.validation.BondValidator;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.function.Function;

public class BondPricingEngine {

    private final DiscountFactorCalculator discountFactorCalculator =
            new DiscountFactorCalculator();

    private static final int PRICE_SCALE = 12;

    private final BondValidator bondValidator;
    private final DayCountCalculator dayCountCalculator;
    private final CashFlowScheduleGenerator scheduleGenerator;

    public BondPricingEngine(
            BondValidator bondValidator,
            DayCountCalculator dayCountCalculator,
            CashFlowScheduleGenerator scheduleGenerator
    ) {
        this.bondValidator = bondValidator;
        this.dayCountCalculator = dayCountCalculator;
        this.scheduleGenerator = scheduleGenerator;
    }

    // Existing fixed-yield pricing method
    public PricingResult price(
            Bond bond,
            MarketData marketData,
            LocalDate valuationDate
    ) {
        bondValidator.validate(bond);

        if (marketData == null || marketData.annualYield() == null) {
            throw new IllegalArgumentException("Market data and yield are required");
        }

        BigDecimal annualYield = marketData.annualYield();

        if (annualYield.compareTo(BigDecimal.ONE.negate()) <= 0) {
            throw new IllegalArgumentException(
                    "Market yield must be greater than -100%"
            );
        }

        return priceUsingYieldProvider(
                bond,
                valuationDate,
                date -> annualYield
        );
    }

    // New yield-curve-based pricing method
    public PricingResult price(
            Bond bond,
            YieldCurve yieldCurve,
            LocalDate valuationDate
    ) {
        bondValidator.validate(bond);

        if (yieldCurve == null) {
            throw new IllegalArgumentException("Yield curve is required");
        }

        return priceUsingYieldProvider(
                bond,
                valuationDate,
                paymentDate -> {
                    BigDecimal remainingTenor =
                            dayCountCalculator.calculate(
                                    valuationDate,
                                    paymentDate,
                                    bond.dayCountConvention()
                            );

                    return yieldCurve.getYield(remainingTenor);
                }
        );
    }

    private PricingResult priceUsingYieldProvider(
            Bond bond,
            LocalDate valuationDate,
            Function<LocalDate, BigDecimal> yieldProvider
    ) {
        if (valuationDate == null) {
            throw new IllegalArgumentException("Valuation date is required");
        }

        if (valuationDate.isBefore(bond.issueDate()) ||
                !valuationDate.isBefore(bond.maturityDate())) {
            throw new IllegalArgumentException(
                    "Valuation date must be on or after issue date and before maturity"
            );
        }

        List<CashFlow> cashFlows = scheduleGenerator.generate(bond);

        int frequency = bond.couponFrequency().getPaymentsPerYear();

        BigDecimal dirtyPrice = BigDecimal.ZERO;

        for (CashFlow cashFlow : cashFlows) {

            if (!cashFlow.paymentDate().isAfter(valuationDate)) {
                continue;
            }

            BigDecimal remainingTenor =
                    dayCountCalculator.calculate(
                            valuationDate,
                            cashFlow.paymentDate(),
                            bond.dayCountConvention()
                    );

            BigDecimal annualYield = yieldProvider.apply(
                    cashFlow.paymentDate()
            );

            BigDecimal discountFactor =
                    discountFactorCalculator.calculate(
                            annualYield,
                            frequency,
                            remainingTenor
                    );

            BigDecimal discountedCashFlow =
                    cashFlow.totalAmount().multiply(
                            discountFactor,
                            java.math.MathContext.DECIMAL128
                    );

            dirtyPrice = dirtyPrice.add(discountedCashFlow);
        }

        dirtyPrice = dirtyPrice.setScale(
                PRICE_SCALE,
                RoundingMode.HALF_EVEN
        );

        BigDecimal accruedInterest =
                calculateAccruedInterest(bond, cashFlows, valuationDate);

        BigDecimal cleanPrice = dirtyPrice.subtract(accruedInterest)
                .setScale(PRICE_SCALE, RoundingMode.HALF_EVEN);

        return new PricingResult(
                dirtyPrice,
                accruedInterest,
                cleanPrice
        );
    }

    private BigDecimal calculateAccruedInterest(
            Bond bond,
            List<CashFlow> cashFlows,
            LocalDate valuationDate
    ) {
        for (CashFlow cashFlow : cashFlows) {

            if (!valuationDate.isBefore(cashFlow.accrualStartDate()) &&
                    valuationDate.isBefore(cashFlow.accrualEndDate())) {

                BigDecimal elapsedFraction =
                        dayCountCalculator.calculate(
                                cashFlow.accrualStartDate(),
                                valuationDate,
                                bond.dayCountConvention()
                        );

                return bond.faceValue()
                        .multiply(bond.couponRate())
                        .multiply(elapsedFraction)
                        .setScale(PRICE_SCALE, RoundingMode.HALF_EVEN);
            }
        }

        return BigDecimal.ZERO.setScale(PRICE_SCALE);
    }
}
