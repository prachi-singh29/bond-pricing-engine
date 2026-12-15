
package com.prachi.bondpricing.pricing;

import java.util.List;
import java.util.Objects;

public class BondPricingBatchService {

    private final BondPricingEngine pricingEngine;

    public BondPricingBatchService(BondPricingEngine pricingEngine) {
        this.pricingEngine = Objects.requireNonNull(
                pricingEngine,
                "Pricing engine is required"
        );
    }

    public List<PricingResult> priceAllFixedYield(
            List<FixedYieldPricingRequest> requests
    ) {

        if (requests == null) {
            throw new IllegalArgumentException(
                    "Pricing requests cannot be null"
            );
        }

        return requests.stream()
                .map(request -> {
                    if (request == null) {
                        throw new IllegalArgumentException(
                                "Pricing request cannot be null"
                        );
                    }

                    return pricingEngine.price(
                            request.bond(),
                            request.marketData(),
                            request.valuationDate()
                    );
                })
                .toList();
    }

    public List<PricingResult> priceAllYieldCurve(
            List<YieldCurvePricingRequest> requests
    ) {

        if (requests == null) {
            throw new IllegalArgumentException(
                    "Pricing requests cannot be null"
            );
        }

        return requests.stream()
                .map(request -> {
                    if (request == null) {
                        throw new IllegalArgumentException(
                                "Pricing request cannot be null"
                        );
                    }

                    return pricingEngine.price(
                            request.bond(),
                            request.yieldCurve(),
                            request.valuationDate()
                    );
                })
                .toList();
    }
}
