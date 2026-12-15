
package com.prachi.bondpricing.pricing;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class DiscountFactorCalculatorTest {

    private final DiscountFactorCalculator calculator =
            new DiscountFactorCalculator();

    @Test
    void shouldCalculateDiscountFactor() {

        BigDecimal result = calculator.calculate(
                new BigDecimal("0.06"),
                2,
                new BigDecimal("1.0")
        );

        // (1 + 0.06 / 2)^(-2)
        BigDecimal expected = new BigDecimal("1.03")
                .pow(2)
                .divide(BigDecimal.ONE, 12, java.math.RoundingMode.HALF_EVEN);

        expected = BigDecimal.ONE.divide(
                new BigDecimal("1.0609"),
                12,
                java.math.RoundingMode.HALF_EVEN
        );

        assertEquals(
                0,
                result.setScale(12, java.math.RoundingMode.HALF_EVEN)
                        .compareTo(expected)
        );
    }

    @Test
    void shouldReturnOneForZeroTenor() {

        BigDecimal result = calculator.calculate(
                new BigDecimal("0.06"),
                2,
                BigDecimal.ZERO
        );

        assertEquals(BigDecimal.ONE, result);
    }

    @Test
    void shouldSupportNegativeYieldAboveMinusOne() {

        BigDecimal result = calculator.calculate(
                new BigDecimal("-0.02"),
                2,
                new BigDecimal("1.0")
        );

        assertTrue(result.compareTo(BigDecimal.ONE) > 0);
    }

    @Test
    void shouldRejectInvalidFrequency() {

        assertThrows(IllegalArgumentException.class, () ->
                calculator.calculate(
                        new BigDecimal("0.06"),
                        0,
                        BigDecimal.ONE
                )
        );
    }

    @Test
    void shouldRejectYieldAtOrBelowMinusOne() {

        assertThrows(IllegalArgumentException.class, () ->
                calculator.calculate(
                        new BigDecimal("-1.0"),
                        2,
                        BigDecimal.ONE
                )
        );
    }

    @Test
    void shouldRejectNegativeTenor() {

        assertThrows(IllegalArgumentException.class, () ->
                calculator.calculate(
                        new BigDecimal("0.06"),
                        2,
                        new BigDecimal("-1.0")
                )
        );
    }
}
