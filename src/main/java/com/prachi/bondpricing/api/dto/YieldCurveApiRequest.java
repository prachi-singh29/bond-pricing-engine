package com.prachi.bondpricing.api.dto;

import com.prachi.bondpricing.model.CouponFrequency;
import com.prachi.bondpricing.model.DayCountConvention;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record YieldCurveApiRequest(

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

        @NotNull(message = "Valuation date is required")
        LocalDate valuationDate,

        @NotEmpty(message = "Yield curve cannot be empty")
        List<@NotNull @Valid YieldCurveNodeApiRequest> yieldCurve

) {
}
