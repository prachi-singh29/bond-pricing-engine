
package com.yubi.bondpricing.pricing;

import com.yubi.bondpricing.market.YieldCurve;
import com.yubi.bondpricing.model.Bond;

import java.time.LocalDate;

public record YieldCurvePricingRequest(
        Bond bond,
        YieldCurve yieldCurve,
        LocalDate valuationDate
) {}
