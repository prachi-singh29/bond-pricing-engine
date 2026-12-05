
package com.yubi.bondpricing.demand;

import java.math.BigDecimal;

public record DemandProjection(
        BigDecimal projectedDemand,
        BigDecimal percentageChange
) {}
