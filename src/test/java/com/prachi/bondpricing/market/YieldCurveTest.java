
package com.prachi.bondpricing.market;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class YieldCurveTest {

    private YieldCurve createCurve() {
        return new YieldCurve(List.of(
                new YieldCurveNode(
                        new BigDecimal("1.0"),
                        new BigDecimal("0.05")
                ),
                new YieldCurveNode(
                        new BigDecimal("3.0"),
                        new BigDecimal("0.06")
                ),
                new YieldCurveNode(
                        new BigDecimal("5.0"),
                        new BigDecimal("0.07")
                )
        ));
    }

    @Test
    void shouldReturnExactYieldAtExistingNode() {
        YieldCurve curve = createCurve();

        assertEquals(
                0,
                curve.getYield(new BigDecimal("3.0"))
                        .compareTo(new BigDecimal("0.06"))
        );
    }

    @Test
    void shouldInterpolateYieldBetweenNodes() {
        YieldCurve curve = createCurve();

        BigDecimal result = curve.getYield(
                new BigDecimal("2.0")
        );

        assertEquals(
                0,
                result.compareTo(new BigDecimal("0.055"))
        );
    }

    @Test
    void shouldInterpolateBetweenUpperNodes() {
        YieldCurve curve = createCurve();

        BigDecimal result = curve.getYield(
                new BigDecimal("4.0")
        );

        assertEquals(
                0,
                result.compareTo(new BigDecimal("0.065"))
        );
    }

    @Test
    void shouldUseFlatExtrapolationOutsideCurve() {
        YieldCurve curve = createCurve();

        assertEquals(
                0,
                curve.getYield(new BigDecimal("0.5"))
                        .compareTo(new BigDecimal("0.05"))
        );

        assertEquals(
                0,
                curve.getYield(new BigDecimal("7.0"))
                        .compareTo(new BigDecimal("0.07"))
        );
    }

    @Test
    void shouldRejectUnsortedNodes() {
        assertThrows(IllegalArgumentException.class, () ->
                new YieldCurve(List.of(
                        new YieldCurveNode(
                                new BigDecimal("3.0"),
                                new BigDecimal("0.06")
                        ),
                        new YieldCurveNode(
                                new BigDecimal("1.0"),
                                new BigDecimal("0.05")
                        )
                ))
        );
    }

    @Test
    void shouldRejectInvalidTenor() {
        YieldCurve curve = createCurve();

        assertThrows(IllegalArgumentException.class, () ->
                curve.getYield(BigDecimal.ZERO)
        );
    }

    @Test
    void shouldRejectYieldBelowNegativeOneHundredPercent() {
        assertThrows(IllegalArgumentException.class, () ->
                new YieldCurve(List.of(
                        new YieldCurveNode(
                                new BigDecimal("1.0"),
                                new BigDecimal("-1.01")
                        )
                ))
        );
    }
}
