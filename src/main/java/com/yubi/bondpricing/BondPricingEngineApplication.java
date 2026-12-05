
package com.yubi.bondpricing;

import com.yubi.bondpricing.conventions.DayCountCalculator;
import com.yubi.bondpricing.market.MarketData;
import com.yubi.bondpricing.model.Bond;
import com.yubi.bondpricing.model.CouponFrequency;
import com.yubi.bondpricing.model.DayCountConvention;
import com.yubi.bondpricing.pricing.BondPricingEngine;
import com.yubi.bondpricing.pricing.PricingResult;
import com.yubi.bondpricing.schedule.CashFlowScheduleGenerator;
import com.yubi.bondpricing.validation.BondValidator;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.math.BigDecimal;
import java.time.LocalDate;

@SpringBootApplication
public class BondPricingEngineApplication {

	public static void main(String[] args) {
		SpringApplication.run(BondPricingEngineApplication.class, args);
	}

	@Bean
	CommandLineRunner samplePricingRunner() {

		return args -> {

			// Initialize pricing components
			BondValidator validator = new BondValidator();
			DayCountCalculator dayCountCalculator = new DayCountCalculator();

			CashFlowScheduleGenerator scheduleGenerator =
					new CashFlowScheduleGenerator(
							dayCountCalculator,
							validator
					);

			BondPricingEngine pricingEngine = new BondPricingEngine(
					validator,
					dayCountCalculator,
					scheduleGenerator
			);

			// Sample bond details
			Bond bond = new Bond(
					new BigDecimal("1000.00"),
					new BigDecimal("0.08"),
					LocalDate.of(2025, 1, 1),
					LocalDate.of(2027, 1, 1),
					CouponFrequency.SEMI_ANNUAL,
					DayCountConvention.ACTUAL_365
			);

			// Market yield
			MarketData marketData =
					new MarketData(new BigDecimal("0.06"));

			// Valuation date
			LocalDate valuationDate =
					LocalDate.of(2025, 4, 1);

			// Calculate bond price
			PricingResult result = pricingEngine.price(
					bond,
					marketData,
					valuationDate
			);

			// Display results
			System.out.println("\n========================================");
			System.out.println("       YUBI BOND PRICING ENGINE");
			System.out.println("========================================");

			System.out.println("Face Value:          " + bond.faceValue());
			System.out.println("Coupon Rate:         " + bond.couponRate());
			System.out.println("Market Yield:        " + marketData.annualYield());
			System.out.println("Valuation Date:      " + valuationDate);

			System.out.println("----------------------------------------");
			System.out.println("Dirty Price:         " + result.dirtyPrice());
			System.out.println("Accrued Interest:    " + result.accruedInterest());
			System.out.println("Clean Price:         " + result.cleanPrice());

			System.out.println("========================================\n");
		};
	}
}
