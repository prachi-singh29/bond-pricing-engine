
package com.prachi.bondpricing.pricing;

import com.prachi.bondpricing.market.MarketData;
import com.prachi.bondpricing.model.Bond;

import java.time.LocalDate;

public record FixedYieldPricingRequest(
        Bond bond,
        MarketData marketData,
        LocalDate valuationDate
) {}
