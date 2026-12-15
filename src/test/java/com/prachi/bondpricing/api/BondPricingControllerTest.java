
package com.prachi.bondpricing.api;

import com.prachi.bondpricing.api.dto.FixedYieldPricingApiRequest;
import com.prachi.bondpricing.api.dto.YieldCurveApiRequest;
import com.prachi.bondpricing.pricing.PricingResult;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.mockito.BDDMockito.given;
import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BondPricingController.class)
class BondPricingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BondPricingApiService pricingService;

    private static final String VALID_REQUEST = """
            {
                "faceValue": 1000.00,
                "couponRate": 0.08,
                "issueDate": "2025-01-01",
                "maturityDate": "2027-01-01",
                "couponFrequency": "SEMI_ANNUAL",
                "dayCountConvention": "ACTUAL_365",
                "annualYield": 0.06,
                "valuationDate": "2025-04-01"
            }
            """;

    private static final String VALID_YIELD_CURVE_REQUEST = """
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
                    {"tenorYears": 2.0, "annualYield": 0.055},
                    {"tenorYears": 3.0, "annualYield": 0.06}
                ]
            }
            """;

    @Test
    void shouldReturnPricingResultForValidRequest() throws Exception {

        given(pricingService.price(any(FixedYieldPricingApiRequest.class)))
                .willReturn(new PricingResult(
                        new BigDecimal("1052.400618695609"),
                        new BigDecimal("19.726027397260"),
                        new BigDecimal("1032.674591298349")
                ));

        mockMvc.perform(post("/api/v1/pricing")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_REQUEST))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dirtyPrice").value(1052.400618695609))
                .andExpect(jsonPath("$.accruedInterest").value(19.726027397260))
                .andExpect(jsonPath("$.cleanPrice").value(1032.674591298349));
    }

    @Test
    void shouldRejectMissingRequiredFields() throws Exception {

        String request = """
                {
                    "faceValue": 1000.00,
                    "couponRate": 0.08
                }
                """;

        mockMvc.perform(post("/api/v1/pricing")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Validation Failed"))
                .andExpect(jsonPath("$.details.issueDate").exists())
                .andExpect(jsonPath("$.details.annualYield").exists());
    }

    @Test
    void shouldRejectNegativeCouponRate() throws Exception {

        String request = """
                {
                    "faceValue": 1000.00,
                    "couponRate": -0.05,
                    "issueDate": "2025-01-01",
                    "maturityDate": "2027-01-01",
                    "couponFrequency": "SEMI_ANNUAL",
                    "dayCountConvention": "ACTUAL_365",
                    "annualYield": 0.06,
                    "valuationDate": "2025-04-01"
                }
                """;

        mockMvc.perform(post("/api/v1/pricing")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details.couponRate")
                        .value("Coupon rate cannot be negative"));
    }

    @Test
    void shouldRejectInvalidEnumValue() throws Exception {

        String request = """
                {
                    "faceValue": 1000.00,
                    "couponRate": 0.08,
                    "issueDate": "2025-01-01",
                    "maturityDate": "2027-01-01",
                    "couponFrequency": "INVALID",
                    "dayCountConvention": "ACTUAL_365",
                    "annualYield": 0.06,
                    "valuationDate": "2025-04-01"
                }
                """;

        mockMvc.perform(post("/api/v1/pricing")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Malformed Request"));
    }

    @Test
    void shouldRejectAnnualYieldBelowMinusOne() throws Exception {

        String request = """
                {
                    "faceValue": 1000.00,
                    "couponRate": 0.08,
                    "issueDate": "2025-01-01",
                    "maturityDate": "2027-01-01",
                    "couponFrequency": "SEMI_ANNUAL",
                    "dayCountConvention": "ACTUAL_365",
                    "annualYield": -1.5,
                    "valuationDate": "2025-04-01"
                }
                """;

        mockMvc.perform(post("/api/v1/pricing")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details.annualYield")
                        .value("Annual yield must be greater than -100%"));
    }

    @Test
    void shouldReturnPricingResultForValidYieldCurveRequest() throws Exception {

        given(pricingService.price(any(YieldCurveApiRequest.class)))
                .willReturn(new PricingResult(
                        new BigDecimal("1063.311652576408"),
                        new BigDecimal("19.726027397260"),
                        new BigDecimal("1043.585625179148")
                ));

        mockMvc.perform(post("/api/v1/pricing/yield-curve")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_YIELD_CURVE_REQUEST))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dirtyPrice").value(1063.311652576408))
                .andExpect(jsonPath("$.accruedInterest").value(19.726027397260))
                .andExpect(jsonPath("$.cleanPrice").value(1043.585625179148));
    }

    @Test
    void shouldRejectEmptyYieldCurve() throws Exception {

        String request = """
                {
                    "faceValue": 1000.00,
                    "couponRate": 0.08,
                    "issueDate": "2025-01-01",
                    "maturityDate": "2027-01-01",
                    "couponFrequency": "SEMI_ANNUAL",
                    "dayCountConvention": "ACTUAL_365",
                    "valuationDate": "2025-04-01",
                    "yieldCurve": []
                }
                """;

        mockMvc.perform(post("/api/v1/pricing/yield-curve")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details.yieldCurve").exists());
    }

    @Test
    void shouldRejectInvalidYieldCurveTenor() throws Exception {

        String request = """
                {
                    "faceValue": 1000.00,
                    "couponRate": 0.08,
                    "issueDate": "2025-01-01",
                    "maturityDate": "2027-01-01",
                    "couponFrequency": "SEMI_ANNUAL",
                    "dayCountConvention": "ACTUAL_365",
                    "valuationDate": "2025-04-01",
                    "yieldCurve": [
                        {"tenorYears": 0, "annualYield": 0.045},
                        {"tenorYears": 1.0, "annualYield": 0.05}
                    ]
                }
                """;

        mockMvc.perform(post("/api/v1/pricing/yield-curve")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details['yieldCurve[0].tenorYears']").exists());
    }

    @Test
    void shouldRejectUnsortedYieldCurveNodes() throws Exception {

        given(pricingService.price(any(YieldCurveApiRequest.class)))
                .willThrow(new IllegalArgumentException(
                        "Yield curve tenors must be strictly increasing"
                ));

        String request = """
            {
                "faceValue": 1000.00,
                "couponRate": 0.08,
                "issueDate": "2025-01-01",
                "maturityDate": "2027-01-01",
                "couponFrequency": "SEMI_ANNUAL",
                "dayCountConvention": "ACTUAL_365",
                "valuationDate": "2025-04-01",
                "yieldCurve": [
                    {"tenorYears": 2.0, "annualYield": 0.055},
                    {"tenorYears": 1.0, "annualYield": 0.05}
                ]
            }
            """;

        mockMvc.perform(post("/api/v1/pricing/yield-curve")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Invalid Request"));
    }
}
