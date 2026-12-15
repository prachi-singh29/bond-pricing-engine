
package com.prachi.bondpricing.demand;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class PriceElasticityCalculator {

    private static final int SCALE = 12;

    public DemandProjection calculate(DemandRequest request) {

        validate(request);

        BigDecimal priceRatio = request.newPrice()
                .divide(request.referencePrice(), 18, RoundingMode.HALF_EVEN);

        double demandFactor = StrictMath.pow(
                priceRatio.doubleValue(),
                -request.elasticity().doubleValue()
        );

        BigDecimal projectedDemand = request.baseDemand()
                .multiply(BigDecimal.valueOf(demandFactor))
                .setScale(SCALE, RoundingMode.HALF_EVEN);

        BigDecimal percentageChange = projectedDemand
                .subtract(request.baseDemand())
                .multiply(BigDecimal.valueOf(100))
                .divide(request.baseDemand(), 8, RoundingMode.HALF_EVEN);

        return new DemandProjection(projectedDemand, percentageChange);
    }

    private void validate(DemandRequest request) {

        if (request == null) {
            throw new IllegalArgumentException("Demand request cannot be null");
        }

        if (request.referencePrice() == null ||
                request.referencePrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Reference price must be positive");
        }

        if (request.newPrice() == null ||
                request.newPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("New price must be positive");
        }

        if (request.baseDemand() == null ||
                request.baseDemand().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Base demand must be positive");
        }

        if (request.elasticity() == null ||
                request.elasticity().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Elasticity cannot be negative");
        }
    }
}
