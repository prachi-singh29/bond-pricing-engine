
package com.prachi.bondpricing.market;

import java.math.BigDecimal;

public record YieldCurveNode(
        BigDecimal tenorYears,
        BigDecimal annualYield
) {}
