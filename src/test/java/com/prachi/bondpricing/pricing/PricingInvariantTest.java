
package com.prachi.bondpricing.pricing;

import com.prachi.bondpricing.conventions.DayCountCalculator;
import com.prachi.bondpricing.market.MarketData;
import com.prachi.bondpricing.model.Bond;
import com.prachi.bondpricing.model.CouponFrequency;
import com.prachi.bondpricing.model.DayCountConvention;
import com.prachi.bondpricing.schedule.CashFlowScheduleGenerator;
import com.prachi.bondpricing.validation.BondValidator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class PricingInvariantTest {

    private BondPricingEngine pricingEngine;
    private DiscountFactorCalculator discountCalculator;

    private final LocalDate valuationDate =
            LocalDate.of(2025, 1, 1);

    @BeforeEach
    void setUp() {

        BondValidator bondValidator = new BondValidator();

        DayCountCalculator dayCountCalculator =
                new DayCountCalculator();

        CashFlowScheduleGenerator scheduleGenerator =
                new CashFlowScheduleGenerator(
                        dayCountCalculator,
                        bondValidator
                );

        pricingEngine = new BondPricingEngine(
                bondValidator,
                dayCountCalculator,
                scheduleGenerator
        );

        discountCalculator = new DiscountFactorCalculator();
    }

    private Bond createBond(
            String faceValue,
            String couponRate
    ) {
        return new Bond(
                new BigDecimal(faceValue),
                new BigDecimal(couponRate),
                LocalDate.of(2025, 1, 1),
                LocalDate.of(2027, 1, 1),
                CouponFrequency.SEMI_ANNUAL,
                DayCountConvention.ACTUAL_365
        );
    }

    @Test
    void higherMarketYieldShouldProduceLowerBondPrice() {

        Bond bond = createBond("1000", "0.08");

        PricingResult lowYield = pricingEngine.price(
                bond,
                new MarketData(new BigDecimal("0.05")),
                valuationDate
        );

        PricingResult highYield = pricingEngine.price(
                bond,
                new MarketData(new BigDecimal("0.10")),
                valuationDate
        );

        assertTrue(
                lowYield.dirtyPrice().compareTo(
                        highYield.dirtyPrice()
                ) > 0
        );
    }

    @Test
    void higherCouponRateShouldProduceHigherBondPrice() {

        Bond lowCouponBond = createBond("1000", "0.04");
        Bond highCouponBond = createBond("1000", "0.08");

        MarketData marketData =
                new MarketData(new BigDecimal("0.06"));

        PricingResult lowCouponResult = pricingEngine.price(
                lowCouponBond,
                marketData,
                valuationDate
        );

        PricingResult highCouponResult = pricingEngine.price(
                highCouponBond,
                marketData,
                valuationDate
        );

        assertTrue(
                highCouponResult.dirtyPrice().compareTo(
                        lowCouponResult.dirtyPrice()
                ) > 0
        );
    }

    @Test
    void doublingFaceValueShouldApproximatelyDoubleBondPrice() {

        Bond originalBond = createBond("1000", "0.08");
        Bond doubledBond = createBond("2000", "0.08");

        MarketData marketData =
                new MarketData(new BigDecimal("0.06"));

        PricingResult originalResult = pricingEngine.price(
                originalBond,
                marketData,
                valuationDate
        );

        PricingResult doubledResult = pricingEngine.price(
                doubledBond,
                marketData,
                valuationDate
        );

        BigDecimal expected = originalResult.dirtyPrice()
                .multiply(new BigDecimal("2"));

        BigDecimal difference = doubledResult.dirtyPrice()
                .subtract(expected)
                .abs();

        assertTrue(
                difference.compareTo(new BigDecimal("0.00000001")) <= 0
        );
    }

    @Test
    void zeroYieldShouldProduceDiscountFactorOfOne() {

        BigDecimal result = discountCalculator.calculate(
                BigDecimal.ZERO,
                2,
                new BigDecimal("2.0")
        );

        assertEquals(
                0,
                result.compareTo(BigDecimal.ONE)
        );
    }

    @Test
    void negativeYieldShouldProduceDiscountFactorGreaterThanOne() {

        BigDecimal result = discountCalculator.calculate(
                new BigDecimal("-0.02"),
                2,
                new BigDecimal("2.0")
        );

        assertTrue(
                result.compareTo(BigDecimal.ONE) > 0
        );
    }

    @Test
    void higherYieldShouldProduceLowerDiscountFactor() {

        BigDecimal lowYieldFactor =
                discountCalculator.calculate(
                        new BigDecimal("0.04"),
                        2,
                        new BigDecimal("2.0")
                );

        BigDecimal highYieldFactor =
                discountCalculator.calculate(
                        new BigDecimal("0.08"),
                        2,
                        new BigDecimal("2.0")
                );

        assertTrue(
                lowYieldFactor.compareTo(highYieldFactor) > 0
        );
    }
}
