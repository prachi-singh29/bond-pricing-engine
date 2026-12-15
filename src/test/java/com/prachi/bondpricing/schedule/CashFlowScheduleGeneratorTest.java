
package com.prachi.bondpricing.schedule;

import com.prachi.bondpricing.conventions.DayCountCalculator;
import com.prachi.bondpricing.model.Bond;
import com.prachi.bondpricing.model.CouponFrequency;
import com.prachi.bondpricing.model.DayCountConvention;
import com.prachi.bondpricing.validation.BondValidator;
import com.prachi.bondpricing.validation.InvalidBondException;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CashFlowScheduleGeneratorTest {

    private final CashFlowScheduleGenerator generator =
            new CashFlowScheduleGenerator(
                    new DayCountCalculator(),
                    new BondValidator()
            );

    @Test
    void shouldGenerateSemiAnnualCashFlows() {

        Bond bond = new Bond(
                new BigDecimal("1000"),
                new BigDecimal("0.08"),
                LocalDate.of(2025, 1, 1),
                LocalDate.of(2027, 1, 1),
                CouponFrequency.SEMI_ANNUAL,
                DayCountConvention.ACTUAL_365
        );

        List<CashFlow> cashFlows = generator.generate(bond);

        assertEquals(4, cashFlows.size());

        // First coupon: 181 / 365 * 1000 * 0.08
        assertEquals(
                0,
                cashFlows.get(0).couponAmount().compareTo(
                        new BigDecimal("39.671232876712")
                )
        );

        // Final payment includes principal
        CashFlow finalFlow = cashFlows.get(3);

        assertEquals(
                0,
                finalFlow.principalAmount().compareTo(
                        new BigDecimal("1000")
                )
        );

        assertEquals(
                0,
                finalFlow.totalAmount().compareTo(
                        new BigDecimal("1040.328767123288")
                )
        );
    }

    @Test
    void shouldGenerateQuarterlyCashFlows() {

        Bond bond = new Bond(
                new BigDecimal("1000"),
                new BigDecimal("0.08"),
                LocalDate.of(2025, 1, 1),
                LocalDate.of(2026, 1, 1),
                CouponFrequency.QUARTERLY,
                DayCountConvention.ACTUAL_365
        );

        List<CashFlow> cashFlows = generator.generate(bond);

        assertEquals(4, cashFlows.size());
    }

    @Test
    void shouldRejectInvalidBond() {

        assertThrows(
                InvalidBondException.class,
                () -> generator.generate(null)
        );
    }

    @Test
    void shouldNotAllowModificationOfGeneratedSchedule() {

        Bond bond = new Bond(
                new BigDecimal("1000"),
                new BigDecimal("0.08"),
                LocalDate.of(2025, 1, 1),
                LocalDate.of(2026, 1, 1),
                CouponFrequency.SEMI_ANNUAL,
                DayCountConvention.ACTUAL_365
        );

        List<CashFlow> cashFlows = generator.generate(bond);

        assertThrows(
                UnsupportedOperationException.class,
                () -> cashFlows.add(cashFlows.get(0))
        );
    }
}
