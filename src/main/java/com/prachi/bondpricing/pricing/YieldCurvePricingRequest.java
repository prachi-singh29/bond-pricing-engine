
package com.prachi.bondpricing.pricing;

import com.prachi.bondpricing.market.YieldCurve;
import com.prachi.bondpricing.model.Bond;

import java.time.LocalDate;

public record YieldCurvePricingRequest(
        Bond bond,
        YieldCurve yieldCurve,
        LocalDate valuationDate
) {}
