
package com.prachi.bondpricing.api;

import com.prachi.bondpricing.api.dto.FixedYieldPricingApiRequest;
import com.prachi.bondpricing.api.dto.YieldCurveApiRequest;
import com.prachi.bondpricing.api.dto.FixedYieldBatchApiRequest;
import com.prachi.bondpricing.api.dto.YieldCurveBatchApiRequest;
import com.prachi.bondpricing.pricing.PricingResult;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/pricing")
public class BondPricingController {

    private final BondPricingApiService pricingService;

    public BondPricingController(BondPricingApiService pricingService) {
        this.pricingService = pricingService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.OK)
    public PricingResult priceBond(
            @Valid @RequestBody FixedYieldPricingApiRequest request) {
        return pricingService.price(request);
    }

    @PostMapping("/yield-curve")
    @ResponseStatus(HttpStatus.OK)
    public PricingResult priceBondUsingYieldCurve(
            @Valid @RequestBody YieldCurveApiRequest request) {
        return pricingService.price(request);
    }

    @PostMapping("/batch")
    @ResponseStatus(HttpStatus.OK)
    public List<PricingResult> priceBatch(
            @Valid @RequestBody FixedYieldBatchApiRequest request) {
        return pricingService.priceBatch(request);
    }

    @PostMapping("/batch/yield-curve")
    @ResponseStatus(HttpStatus.OK)
    public List<PricingResult> priceBatchUsingYieldCurve(
            @Valid @RequestBody YieldCurveBatchApiRequest request) {
        return pricingService.priceBatchUsingYieldCurve(request);
    }
}
