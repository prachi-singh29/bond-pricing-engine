package com.prachi.bondpricing.api.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record YieldCurveNodeApiRequest(

        @NotNull(message = "Tenor is required")
        @DecimalMin(value = "0.0", inclusive = false,
                message = "Tenor must be greater than zero")
        BigDecimal tenorYears,

        @NotNull(message = "Annual yield is required")
        @DecimalMin(value = "-1.0", inclusive = false,
                message = "Yield must be greater than -100%")
        BigDecimal annualYield

) {
}
