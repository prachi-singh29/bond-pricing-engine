
package com.prachi.bondpricing.benchmark;

import com.prachi.bondpricing.conventions.DayCountCalculator;
import com.prachi.bondpricing.market.MarketData;
import com.prachi.bondpricing.model.Bond;
import com.prachi.bondpricing.model.CouponFrequency;
import com.prachi.bondpricing.model.DayCountConvention;
import com.prachi.bondpricing.pricing.BondPricingBatchService;
import com.prachi.bondpricing.pricing.BondPricingEngine;
import com.prachi.bondpricing.pricing.FixedYieldPricingRequest;
import com.prachi.bondpricing.schedule.CashFlowScheduleGenerator;
import com.prachi.bondpricing.validation.BondValidator;

import org.openjdk.jmh.annotations.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.IntStream;

@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MILLISECONDS)
@Warmup(iterations = 3, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(2)
public class BondPricingBenchmark {

    private BondPricingEngine pricingEngine;
    private BondPricingBatchService batchService;

    private Bond bond;
    private MarketData marketData;
    private LocalDate valuationDate;

    private List<FixedYieldPricingRequest> batch100;
    private List<FixedYieldPricingRequest> batch1000;

    @Setup(Level.Trial)
    public void setup() {

        BondValidator validator = new BondValidator();

        DayCountCalculator dayCountCalculator =
                new DayCountCalculator();

        CashFlowScheduleGenerator generator =
                new CashFlowScheduleGenerator(
                        dayCountCalculator,
                        validator
                );

        pricingEngine = new BondPricingEngine(
                validator,
                dayCountCalculator,
                generator
        );

        batchService = new BondPricingBatchService(pricingEngine);

        bond = new Bond(
                new BigDecimal("1000"),
                new BigDecimal("0.08"),
                LocalDate.of(2025, 1, 1),
                LocalDate.of(2027, 1, 1),
                CouponFrequency.SEMI_ANNUAL,
                DayCountConvention.ACTUAL_365
        );

        marketData = new MarketData(
                new BigDecimal("0.06")
        );

        valuationDate = LocalDate.of(2025, 1, 1);

        batch100 = createBatch(100);
        batch1000 = createBatch(1000);
    }

    private List<FixedYieldPricingRequest> createBatch(int size) {

        return IntStream.range(0, size)
                .mapToObj(i -> new FixedYieldPricingRequest(
                        bond,
                        marketData,
                        valuationDate
                ))
                .toList();
    }

    @Benchmark
    public Object priceSingleBond() {

        return pricingEngine.price(
                bond,
                marketData,
                valuationDate
        );
    }

    @Benchmark
    public Object priceBatch100() {

        return batchService.priceAllFixedYield(batch100);
    }

    @Benchmark
    public Object priceBatch1000() {

        return batchService.priceAllFixedYield(batch1000);
    }
}
