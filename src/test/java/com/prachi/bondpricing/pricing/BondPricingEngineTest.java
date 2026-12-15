
package com.prachi.bondpricing.pricing;

import com.prachi.bondpricing.conventions.DayCountCalculator;
import com.prachi.bondpricing.market.MarketData;
import com.prachi.bondpricing.model.Bond;
import com.prachi.bondpricing.model.CouponFrequency;
import com.prachi.bondpricing.model.DayCountConvention;
import com.prachi.bondpricing.schedule.CashFlowScheduleGenerator;
import com.prachi.bondpricing.validation.BondValidator;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class BondPricingEngineTest {

    private final BondValidator validator = new BondValidator();

    private final DayCountCalculator calculator =
            new DayCountCalculator();

    private final BondPricingEngine pricingEngine =
            new BondPricingEngine(
                    validator,
                    calculator,
                    new CashFlowScheduleGenerator(
                            calculator, validator
                    )
            );

    private final Bond bond = new Bond(
            new BigDecimal("1000"),
            new BigDecimal("0.08"),
            LocalDate.of(2025, 1, 1),
            LocalDate.of(2027, 1, 1),
            CouponFrequency.SEMI_ANNUAL,
            DayCountConvention.ACTUAL_365
    );

    @Test
    void shouldCalculateBondPrice() {

        PricingResult result = pricingEngine.price(
                bond,
                new MarketData(new BigDecimal("0.10")),
                LocalDate.of(2025, 1, 1)
        );

        assertNotNull(result);
        assertTrue(result.dirtyPrice().compareTo(BigDecimal.ZERO) > 0);
        assertTrue(result.cleanPrice().compareTo(BigDecimal.ZERO) > 0);

        assertEquals(
                0,
                result.accruedInterest().compareTo(BigDecimal.ZERO)
        );
    }

    @Test
    void bondPriceShouldDecreaseWhenMarketYieldIncreases() {

        PricingResult lowYield = pricingEngine.price(
                bond,
                new MarketData(new BigDecimal("0.06")),
                LocalDate.of(2025, 1, 1)
        );

        PricingResult highYield = pricingEngine.price(
                bond,
                new MarketData(new BigDecimal("0.12")),
                LocalDate.of(2025, 1, 1)
        );

        assertTrue(
                lowYield.dirtyPrice()
                        .compareTo(highYield.dirtyPrice()) > 0
        );
    }

    @Test
    void shouldCalculateAccruedInterest() {

        PricingResult result = pricingEngine.price(
                bond,
                new MarketData(new BigDecimal("0.10")),
                LocalDate.of(2025, 4, 1)
        );

        assertTrue(
                result.accruedInterest()
                        .compareTo(BigDecimal.ZERO) > 0
        );
    }

    @Test
    void shouldRejectInvalidMarketYield() {

        assertThrows(
                IllegalArgumentException.class,
                () -> pricingEngine.price(
                        bond,
                        new MarketData(new BigDecimal("-1.0")),
                        LocalDate.of(2025, 1, 1)
                )
        );
    }

    @Test
    void cleanPriceShouldEqualDirtyPriceMinusAccruedInterest() {

        PricingResult result = pricingEngine.price(
                bond,
                new MarketData(new BigDecimal("0.10")),
                LocalDate.of(2025, 4, 1)
        );

        BigDecimal expected = result.dirtyPrice()
                .subtract(result.accruedInterest());

        assertEquals(
                0,
                expected.compareTo(result.cleanPrice())
        );
    }
}
