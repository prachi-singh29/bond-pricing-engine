
package com.prachi.bondpricing.api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record FixedYieldBatchApiRequest(

        @NotEmpty(message = "Pricing requests cannot be empty")
        List<@Valid FixedYieldPricingApiRequest> requests

) {
}
