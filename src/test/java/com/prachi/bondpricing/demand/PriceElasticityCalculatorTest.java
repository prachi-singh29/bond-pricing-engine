
package com.prachi.bondpricing.demand;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class PriceElasticityCalculatorTest {

    private final PriceElasticityCalculator calculator =
            new PriceElasticityCalculator();

    @Test
    void demandShouldDecreaseWhenPriceIncreases() {

        DemandRequest request = new DemandRequest(
                new BigDecimal("100"),
                new BigDecimal("110"),
                new BigDecimal("1000"),
                new BigDecimal("2")
        );

        DemandProjection result = calculator.calculate(request);

        assertTrue(result.projectedDemand()
                .compareTo(new BigDecimal("1000")) < 0);
    }

    @Test
    void demandShouldIncreaseWhenPriceDecreases() {

        DemandRequest request = new DemandRequest(
                new BigDecimal("100"),
                new BigDecimal("90"),
                new BigDecimal("1000"),
                new BigDecimal("2")
        );

        DemandProjection result = calculator.calculate(request);

        assertTrue(result.projectedDemand()
                .compareTo(new BigDecimal("1000")) > 0);
    }

    @Test
    void demandShouldRemainUnchangedWhenPriceIsUnchanged() {

        DemandRequest request = new DemandRequest(
                new BigDecimal("100"),
                new BigDecimal("100"),
                new BigDecimal("1000"),
                new BigDecimal("2")
        );

        DemandProjection result = calculator.calculate(request);

        assertEquals(0, result.percentageChange()
                .compareTo(BigDecimal.ZERO));
    }

    @Test
    void higherElasticityShouldCauseLargerDemandChange() {

        DemandRequest lowElasticity = new DemandRequest(
                new BigDecimal("100"),
                new BigDecimal("110"),
                new BigDecimal("1000"),
                new BigDecimal("1")
        );

        DemandRequest highElasticity = new DemandRequest(
                new BigDecimal("100"),
                new BigDecimal("110"),
                new BigDecimal("1000"),
                new BigDecimal("3")
        );

        BigDecimal lowChange = calculator.calculate(lowElasticity)
                .percentageChange();

        BigDecimal highChange = calculator.calculate(highElasticity)
                .percentageChange();

        assertTrue(highChange.compareTo(lowChange) < 0);
    }

    @Test
    void shouldRejectInvalidPrices() {

        DemandRequest request = new DemandRequest(
                new BigDecimal("0"),
                new BigDecimal("110"),
                new BigDecimal("1000"),
                new BigDecimal("2")
        );

        assertThrows(IllegalArgumentException.class,
                () -> calculator.calculate(request));
    }
}
