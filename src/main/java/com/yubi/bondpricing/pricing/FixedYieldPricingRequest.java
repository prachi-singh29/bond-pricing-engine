
package com.yubi.bondpricing.pricing;

import com.yubi.bondpricing.market.MarketData;
import com.yubi.bondpricing.model.Bond;

import java.time.LocalDate;

public record FixedYieldPricingRequest(
        Bond bond,
        MarketData marketData,
        LocalDate valuationDate
) {}
