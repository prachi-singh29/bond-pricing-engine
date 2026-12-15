
package com.prachi.bondpricing.demand;

import java.math.BigDecimal;

public record DemandRequest(
        BigDecimal referencePrice,
        BigDecimal newPrice,
        BigDecimal baseDemand,
        BigDecimal elasticity
) {}
