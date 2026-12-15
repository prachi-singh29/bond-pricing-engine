
package com.prachi.bondpricing.pricing;

import ch.obermuhlner.math.big.BigDecimalMath;

import java.math.BigDecimal;
import java.math.MathContext;

public class DiscountFactorCalculator {

    private static final MathContext MC = MathContext.DECIMAL128;

    public BigDecimal calculate(
            BigDecimal annualYield,
            int frequency,
            BigDecimal remainingTenor
    ) {

        if (annualYield == null || remainingTenor == null) {
            throw new IllegalArgumentException(
                    "Yield and remaining tenor are required"
            );
        }

        if (frequency <= 0) {
            throw new IllegalArgumentException(
                    "Coupon frequency must be positive"
            );
        }

        if (annualYield.compareTo(BigDecimal.ONE.negate()) <= 0) {
            throw new IllegalArgumentException(
                    "Annual yield must be greater than -100%"
            );
        }

        if (remainingTenor.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Remaining tenor cannot be negative"
            );
        }

        if (remainingTenor.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ONE;
        }

        BigDecimal periodicRate = annualYield.divide(
                BigDecimal.valueOf(frequency),
                MC
        );

        BigDecimal base = BigDecimal.ONE.add(periodicRate, MC);

        BigDecimal exponent = remainingTenor.multiply(
                BigDecimal.valueOf(frequency),
                MC
        ).negate();

        return BigDecimalMath.pow(base, exponent, MC);
    }
}
