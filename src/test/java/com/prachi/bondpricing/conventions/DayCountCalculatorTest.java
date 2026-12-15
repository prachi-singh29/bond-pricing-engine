
package com.prachi.bondpricing.conventions;

import com.prachi.bondpricing.model.DayCountConvention;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.math.RoundingMode;

import static org.junit.jupiter.api.Assertions.*;

class DayCountCalculatorTest {

    private final DayCountCalculator calculator =
            new DayCountCalculator();

    @Test
    void shouldCalculateActual360() {

        BigDecimal result = calculator.calculate(
                LocalDate.of(2025, 1, 1),
                LocalDate.of(2025, 7, 1),
                DayCountConvention.ACTUAL_360
        );

        assertEquals(
                0,
                result.setScale(12, RoundingMode.HALF_EVEN)
                        .compareTo(new BigDecimal("0.502777777778"))
        );
    }

    @Test
    void shouldCalculateActual365() {

        BigDecimal result = calculator.calculate(
                LocalDate.of(2025, 1, 1),
                LocalDate.of(2026, 1, 1),
                DayCountConvention.ACTUAL_365
        );

        assertEquals(
                0,
                result.compareTo(new BigDecimal("1.000000000000"))
        );
    }

    @Test
    void shouldHandleLeapYearInActualActual() {

        BigDecimal result = calculator.calculate(
                LocalDate.of(2024, 1, 1),
                LocalDate.of(2025, 1, 1),
                DayCountConvention.ACTUAL_ACTUAL
        );

        assertEquals(
                0,
                result.compareTo(new BigDecimal("1.000000000000"))
        );
    }

    @Test
    void shouldCalculateThirty360() {

        BigDecimal result = calculator.calculate(
                LocalDate.of(2025, 1, 1),
                LocalDate.of(2025, 7, 1),
                DayCountConvention.THIRTY_360
        );

        assertEquals(
                0,
                result.compareTo(new BigDecimal("0.500000000000"))
        );
    }

    @Test
    void shouldRejectEndDateBeforeStartDate() {

        assertThrows(
                IllegalArgumentException.class,
                () -> calculator.calculate(
                        LocalDate.of(2025, 7, 1),
                        LocalDate.of(2025, 1, 1),
                        DayCountConvention.ACTUAL_360
                )
        );
    }
}
