
package com.prachi.bondpricing.api;

import com.prachi.bondpricing.api.dto.FixedYieldPricingApiRequest;
import com.prachi.bondpricing.api.dto.YieldCurveApiRequest;
import com.prachi.bondpricing.api.dto.FixedYieldBatchApiRequest;
import com.prachi.bondpricing.api.dto.YieldCurveBatchApiRequest;

import com.prachi.bondpricing.market.MarketData;
import com.prachi.bondpricing.market.YieldCurve;
import com.prachi.bondpricing.market.YieldCurveNode;
import com.prachi.bondpricing.model.Bond;
import com.prachi.bondpricing.pricing.BondPricingEngine;
import com.prachi.bondpricing.pricing.BondPricingBatchService;
import com.prachi.bondpricing.pricing.FixedYieldPricingRequest;
import com.prachi.bondpricing.pricing.YieldCurvePricingRequest;
import com.prachi.bondpricing.pricing.PricingResult;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BondPricingApiService {

    private final BondPricingEngine pricingEngine;
    private final BondPricingBatchService batchService;

    public BondPricingApiService(
            BondPricingEngine pricingEngine,
            BondPricingBatchService batchService) {
        this.pricingEngine = pricingEngine;
        this.batchService = batchService;
    }

    public PricingResult price(FixedYieldPricingApiRequest request) {

        Bond bond = new Bond(
                request.faceValue(),
                request.couponRate(),
                request.issueDate(),
                request.maturityDate(),
                request.couponFrequency(),
                request.dayCountConvention()
        );

        MarketData marketData = new MarketData(request.annualYield());

        return pricingEngine.price(
                bond,
                marketData,
                request.valuationDate()
        );
    }

    public PricingResult price(YieldCurveApiRequest request) {

        Bond bond = new Bond(
                request.faceValue(),
                request.couponRate(),
                request.issueDate(),
                request.maturityDate(),
                request.couponFrequency(),
                request.dayCountConvention()
        );

        List<YieldCurveNode> nodes = request.yieldCurve()
                .stream()
                .map(node -> new YieldCurveNode(
                        node.tenorYears(),
                        node.annualYield()
                ))
                .toList();

        YieldCurve yieldCurve = new YieldCurve(nodes);

        return pricingEngine.price(
                bond,
                yieldCurve,
                request.valuationDate()
        );
    }

    public List<PricingResult> priceBatch(
            FixedYieldBatchApiRequest request) {

        List<FixedYieldPricingRequest> pricingRequests =
                request.requests().stream()
                        .map(item -> new FixedYieldPricingRequest(
                                new Bond(
                                        item.faceValue(),
                                        item.couponRate(),
                                        item.issueDate(),
                                        item.maturityDate(),
                                        item.couponFrequency(),
                                        item.dayCountConvention()
                                ),
                                new MarketData(item.annualYield()),
                                item.valuationDate()
                        ))
                        .toList();

        return batchService.priceAllFixedYield(pricingRequests);
    }

    public List<PricingResult> priceBatchUsingYieldCurve(
            YieldCurveBatchApiRequest request) {

        List<YieldCurvePricingRequest> pricingRequests =
                request.requests().stream()
                        .map(item -> {

                            Bond bond = new Bond(
                                    item.faceValue(),
                                    item.couponRate(),
                                    item.issueDate(),
                                    item.maturityDate(),
                                    item.couponFrequency(),
                                    item.dayCountConvention()
                            );

                            List<YieldCurveNode> nodes =
                                    item.yieldCurve().stream()
                                            .map(node -> new YieldCurveNode(
                                                    node.tenorYears(),
                                                    node.annualYield()
                                            ))
                                            .toList();

                            YieldCurve curve = new YieldCurve(nodes);

                            return new YieldCurvePricingRequest(
                                    bond,
                                    curve,
                                    item.valuationDate()
                            );
                        })
                        .toList();

        return batchService.priceAllYieldCurve(pricingRequests);
    }
}
