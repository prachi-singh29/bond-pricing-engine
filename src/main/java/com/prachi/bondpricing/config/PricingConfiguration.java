package com.prachi.bondpricing.config;

import com.prachi.bondpricing.conventions.DayCountCalculator;
import com.prachi.bondpricing.pricing.BondPricingEngine;
import com.prachi.bondpricing.schedule.CashFlowScheduleGenerator;
import com.prachi.bondpricing.validation.BondValidator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import com.prachi.bondpricing.pricing.BondPricingBatchService;

@Configuration
public class PricingConfiguration {

    @Bean
    public BondValidator bondValidator() {
        return new BondValidator();
    }

    @Bean
    public DayCountCalculator dayCountCalculator() {
        return new DayCountCalculator();
    }

    @Bean
    public CashFlowScheduleGenerator cashFlowScheduleGenerator(
            DayCountCalculator dayCountCalculator,
            BondValidator bondValidator
    ) {
        return new CashFlowScheduleGenerator(
                dayCountCalculator,
                bondValidator
        );
    }

    @Bean
    public BondPricingEngine bondPricingEngine(
            BondValidator bondValidator,
            DayCountCalculator dayCountCalculator,
            CashFlowScheduleGenerator scheduleGenerator
    ) {
        return new BondPricingEngine(
                bondValidator,
                dayCountCalculator,
                scheduleGenerator
        );
    }

    @Bean
    public BondPricingBatchService bondPricingBatchService(
            BondPricingEngine pricingEngine) {
        return new BondPricingBatchService(pricingEngine);
    }
}
