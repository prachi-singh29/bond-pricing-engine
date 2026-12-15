
package com.prachi.bondpricing.pricing;

import java.math.BigDecimal;

public record PricingResult(

        BigDecimal dirtyPrice,

        BigDecimal accruedInterest,

        BigDecimal cleanPrice

) {
}
