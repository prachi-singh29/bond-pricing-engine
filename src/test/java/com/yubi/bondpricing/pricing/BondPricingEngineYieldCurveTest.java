
package com.yubi.bondpricing.pricing;

import com.yubi.bondpricing.conventions.DayCountCalculator;
import com.yubi.bondpricing.market.MarketData;
import com.yubi.bondpricing.market.YieldCurve;
import com.yubi.bondpricing.market.YieldCurveNode;
import com.yubi.bondpricing.model.Bond;
import com.yubi.bondpricing.model.CouponFrequency;
import com.yubi.bondpricing.model.DayCountConvention;
import com.yubi.bondpricing.schedule.CashFlowScheduleGenerator;
import com.yubi.bondpricing.validation.BondValidator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BondPricingEngineYieldCurveTest {

    private BondPricingEngine pricingEngine;
    private Bond bond;

    @BeforeEach
    void setUp() {

        BondValidator bondValidator = new BondValidator();
        DayCountCalculator dayCountCalculator = new DayCountCalculator();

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

        bond = new Bond(
                new BigDecimal("1000"),
                new BigDecimal("0.08"),
                LocalDate.of(2025, 1, 1),
                LocalDate.of(2027, 1, 1),
                CouponFrequency.SEMI_ANNUAL,
                DayCountConvention.ACTUAL_365
        );
    }

    private YieldCurve createFlatCurve(String yield) {
        return new YieldCurve(List.of(
                new YieldCurveNode(
                        new BigDecimal("0.1"),
                        new BigDecimal(yield)
                ),
                new YieldCurveNode(
                        new BigDecimal("3.0"),
                        new BigDecimal(yield)
                )
        ));
    }

    @Test
    void shouldCalculateBondPriceUsingYieldCurve() {

        YieldCurve curve = createFlatCurve("0.06");

        PricingResult result = pricingEngine.price(
                bond,
                curve,
                LocalDate.of(2025, 1, 1)
        );

        assertNotNull(result);
        assertTrue(result.dirtyPrice().compareTo(BigDecimal.ZERO) > 0);
        assertTrue(result.cleanPrice().compareTo(BigDecimal.ZERO) > 0);
    }

    @Test
    void flatYieldCurveShouldMatchFixedYieldPricing() {

        YieldCurve curve = createFlatCurve("0.06");

        PricingResult curveResult = pricingEngine.price(
                bond,
                curve,
                LocalDate.of(2025, 1, 1)
        );

        PricingResult fixedYieldResult = pricingEngine.price(
                bond,
                new MarketData(new BigDecimal("0.06")),
                LocalDate.of(2025, 1, 1)
        );

        assertEquals(
                0,
                curveResult.dirtyPrice().compareTo(
                        fixedYieldResult.dirtyPrice()
                )
        );
    }

    @Test
    void higherYieldCurveShouldProduceLowerBondPrice() {

        YieldCurve lowYieldCurve = createFlatCurve("0.05");
        YieldCurve highYieldCurve = createFlatCurve("0.10");

        PricingResult lowYieldResult = pricingEngine.price(
                bond,
                lowYieldCurve,
                LocalDate.of(2025, 1, 1)
        );

        PricingResult highYieldResult = pricingEngine.price(
                bond,
                highYieldCurve,
                LocalDate.of(2025, 1, 1)
        );

        assertTrue(
                lowYieldResult.dirtyPrice().compareTo(
                        highYieldResult.dirtyPrice()
                ) > 0
        );
    }

    @Test
    void shouldRejectNullYieldCurve() {

        assertThrows(IllegalArgumentException.class, () ->
                pricingEngine.price(
                        bond,
                        (YieldCurve) null,
                        LocalDate.of(2025, 1, 1)
                )
        );
    }
}
