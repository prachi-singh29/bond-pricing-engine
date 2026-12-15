package com.prachi.bondpricing.api.dto;

import com.prachi.bondpricing.model.CouponFrequency;
import com.prachi.bondpricing.model.DayCountConvention;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public record FixedYieldPricingApiRequest(

        @NotNull(message = "Face value is required")
        @DecimalMin(value = "0.0", inclusive = false,
                message = "Face value must be greater than zero")
        BigDecimal faceValue,

        @NotNull(message = "Coupon rate is required")
        @DecimalMin(value = "0.0",
                message = "Coupon rate cannot be negative")
        BigDecimal couponRate,

        @NotNull(message = "Issue date is required")
        LocalDate issueDate,

        @NotNull(message = "Maturity date is required")
        LocalDate maturityDate,

        @NotNull(message = "Coupon frequency is required")
        CouponFrequency couponFrequency,

        @NotNull(message = "Day-count convention is required")
        DayCountConvention dayCountConvention,

        @NotNull(message = "Annual yield is required")
        @DecimalMin(value = "-1.0", inclusive = false,
                message = "Annual yield must be greater than -100%")
        BigDecimal annualYield,

        @NotNull(message = "Valuation date is required")
        LocalDate valuationDate

) {
}
