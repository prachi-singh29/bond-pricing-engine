
package com.prachi.bondpricing.pricing;

import com.prachi.bondpricing.conventions.DayCountCalculator;
import com.prachi.bondpricing.market.MarketData;
import com.prachi.bondpricing.market.YieldCurve;
import com.prachi.bondpricing.market.YieldCurveNode;
import com.prachi.bondpricing.model.Bond;
import com.prachi.bondpricing.model.CouponFrequency;
import com.prachi.bondpricing.model.DayCountConvention;
import com.prachi.bondpricing.schedule.CashFlowScheduleGenerator;
import com.prachi.bondpricing.validation.BondValidator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BondPricingBatchServiceTest {

    private BondPricingBatchService batchService;

    private final LocalDate valuationDate =
            LocalDate.of(2025, 1, 1);

    @BeforeEach
    void setUp() {

        BondValidator validator = new BondValidator();
        DayCountCalculator calculator = new DayCountCalculator();

        CashFlowScheduleGenerator generator =
                new CashFlowScheduleGenerator(calculator, validator);

        BondPricingEngine engine =
                new BondPricingEngine(validator, calculator, generator);

        batchService = new BondPricingBatchService(engine);
    }

    private Bond createBond(String faceValue, String couponRate) {
        return new Bond(
                new BigDecimal(faceValue),
                new BigDecimal(couponRate),
                LocalDate.of(2025, 1, 1),
                LocalDate.of(2027, 1, 1),
                CouponFrequency.SEMI_ANNUAL,
                DayCountConvention.ACTUAL_365
        );
    }

    @Test
    void shouldPriceMultipleBonds() {

        List<FixedYieldPricingRequest> requests = List.of(
                new FixedYieldPricingRequest(
                        createBond("1000", "0.08"),
                        new MarketData(new BigDecimal("0.06")),
                        valuationDate
                ),
                new FixedYieldPricingRequest(
                        createBond("2000", "0.07"),
                        new MarketData(new BigDecimal("0.06")),
                        valuationDate
                )
        );

        List<PricingResult> results =
                batchService.priceAllFixedYield(requests);

        assertEquals(2, results.size());

        assertTrue(results.get(0).dirtyPrice().compareTo(BigDecimal.ZERO) > 0);
        assertTrue(results.get(1).dirtyPrice().compareTo(BigDecimal.ZERO) > 0);
    }

    @Test
    void shouldPreserveRequestOrder() {

        List<FixedYieldPricingRequest> requests = List.of(
                new FixedYieldPricingRequest(
                        createBond("1000", "0.08"),
                        new MarketData(new BigDecimal("0.05")),
                        valuationDate
                ),
                new FixedYieldPricingRequest(
                        createBond("1000", "0.08"),
                        new MarketData(new BigDecimal("0.10")),
                        valuationDate
                )
        );

        List<PricingResult> results =
                batchService.priceAllFixedYield(requests);

        assertTrue(
                results.get(0).dirtyPrice().compareTo(
                        results.get(1).dirtyPrice()
                ) > 0
        );
    }

    @Test
    void shouldPriceBondsUsingYieldCurves() {

        YieldCurve curve = new YieldCurve(List.of(
                new YieldCurveNode(
                        new BigDecimal("0.1"),
                        new BigDecimal("0.05")
                ),
                new YieldCurveNode(
                        new BigDecimal("3.0"),
                        new BigDecimal("0.06")
                )
        ));

        List<YieldCurvePricingRequest> requests = List.of(
                new YieldCurvePricingRequest(
                        createBond("1000", "0.08"),
                        curve,
                        valuationDate
                ),
                new YieldCurvePricingRequest(
                        createBond("2000", "0.08"),
                        curve,
                        valuationDate
                )
        );

        List<PricingResult> results =
                batchService.priceAllYieldCurve(requests);

        assertEquals(2, results.size());

        assertTrue(
                results.get(1).dirtyPrice().compareTo(
                        results.get(0).dirtyPrice()
                ) > 0
        );
    }

    @Test
    void shouldReturnEmptyListForEmptyBatch() {

        List<PricingResult> results =
                batchService.priceAllFixedYield(List.of());

        assertTrue(results.isEmpty());
    }

    @Test
    void shouldRejectNullRequest() {

        List<FixedYieldPricingRequest> requests =
                Arrays.asList((FixedYieldPricingRequest) null);

        assertThrows(
                IllegalArgumentException.class,
                () -> batchService.priceAllFixedYield(requests)
        );
    }

    @Test
    void shouldRejectNullRequestList() {

        assertThrows(
                IllegalArgumentException.class,
                () -> batchService.priceAllFixedYield(null)
        );
    }

    @Test
    void shouldReturnUnmodifiableResults() {

        List<FixedYieldPricingRequest> requests = List.of(
                new FixedYieldPricingRequest(
                        createBond("1000", "0.08"),
                        new MarketData(new BigDecimal("0.06")),
                        valuationDate
                )
        );

        List<PricingResult> results =
                batchService.priceAllFixedYield(requests);

        assertThrows(
                UnsupportedOperationException.class,
                () -> results.add(results.get(0))
        );
    }
}
