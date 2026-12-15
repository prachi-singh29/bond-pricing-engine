package com.prachi.bondpricing.api;

import com.prachi.bondpricing.api.dto.FixedYieldBatchApiRequest;
import com.prachi.bondpricing.api.dto.YieldCurveBatchApiRequest;
import com.prachi.bondpricing.pricing.PricingResult;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BondPricingController.class)
class BondPricingBatchControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BondPricingApiService pricingService;

    private static final String VALID_FIXED_BATCH = """
            {
                "requests": [
                    {
                        "faceValue": 1000.00,
                        "couponRate": 0.08,
                        "issueDate": "2025-01-01",
                        "maturityDate": "2027-01-01",
                        "couponFrequency": "SEMI_ANNUAL",
                        "dayCountConvention": "ACTUAL_365",
                        "annualYield": 0.06,
                        "valuationDate": "2025-04-01"
                    },
                    {
                        "faceValue": 2000.00,
                        "couponRate": 0.07,
                        "issueDate": "2025-01-01",
                        "maturityDate": "2027-01-01",
                        "couponFrequency": "SEMI_ANNUAL",
                        "dayCountConvention": "ACTUAL_365",
                        "annualYield": 0.06,
                        "valuationDate": "2025-04-01"
                    }
                ]
            }
            """;

    private static final String VALID_YIELD_CURVE_BATCH = """
            {
                "requests": [
                    {
                        "faceValue": 1000.00,
                        "couponRate": 0.08,
                        "issueDate": "2025-01-01",
                        "maturityDate": "2027-01-01",
                        "couponFrequency": "SEMI_ANNUAL",
                        "dayCountConvention": "ACTUAL_365",
                        "valuationDate": "2025-04-01",
                        "yieldCurve": [
                            {"tenorYears": 0.5, "annualYield": 0.045},
                            {"tenorYears": 1.0, "annualYield": 0.05},
                            {"tenorYears": 2.0, "annualYield": 0.055}
                        ]
                    }
                ]
            }
            """;

    @Test
    void shouldPriceMultipleBondsUsingFixedYield() throws Exception {

        given(pricingService.priceBatch(any(FixedYieldBatchApiRequest.class)))
                .willReturn(List.of(
                        new PricingResult(
                                new BigDecimal("1052.400618695609"),
                                new BigDecimal("19.726027397260"),
                                new BigDecimal("1032.674591298349")
                        ),
                        new PricingResult(
                                new BigDecimal("2067.084415197794"),
                                new BigDecimal("34.520547945205"),
                                new BigDecimal("2032.563867252589")
                        )
                ));

        mockMvc.perform(post("/api/v1/pricing/batch")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_FIXED_BATCH))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].dirtyPrice").value(1052.400618695609))
                .andExpect(jsonPath("$[1].dirtyPrice").value(2067.084415197794));
    }

    @Test
    void shouldPriceMultipleBondsUsingYieldCurve() throws Exception {

        given(pricingService.priceBatchUsingYieldCurve(
                any(YieldCurveBatchApiRequest.class)))
                .willReturn(List.of(
                        new PricingResult(
                                new BigDecimal("1063.311652576408"),
                                new BigDecimal("19.726027397260"),
                                new BigDecimal("1043.585625179148")
                        )
                ));

        mockMvc.perform(post("/api/v1/pricing/batch/yield-curve")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_YIELD_CURVE_BATCH))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].dirtyPrice").value(1063.311652576408));
    }

    @Test
    void shouldRejectEmptyFixedYieldBatch() throws Exception {

        mockMvc.perform(post("/api/v1/pricing/batch")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"requests": []}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details.requests").exists());
    }

    @Test
    void shouldRejectEmptyYieldCurveBatch() throws Exception {

        mockMvc.perform(post("/api/v1/pricing/batch/yield-curve")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"requests": []}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details.requests").exists());
    }
}
