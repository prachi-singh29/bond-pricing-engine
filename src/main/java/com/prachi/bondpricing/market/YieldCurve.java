
package com.prachi.bondpricing.market;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.List;

public class YieldCurve {

    private static final MathContext MC = MathContext.DECIMAL128;

    private final List<YieldCurveNode> nodes;

    public YieldCurve(List<YieldCurveNode> nodes) {

        if (nodes == null || nodes.isEmpty()) {
            throw new IllegalArgumentException(
                    "Yield curve must contain at least one node"
            );
        }

        for (int i = 0; i < nodes.size(); i++) {

            YieldCurveNode node = nodes.get(i);

            if (node == null ||
                    node.tenorYears() == null ||
                    node.annualYield() == null) {
                throw new IllegalArgumentException(
                        "Yield curve nodes cannot contain null values"
                );
            }

            if (node.tenorYears().compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException(
                        "Tenor must be greater than zero"
                );
            }

            if (node.annualYield().compareTo(BigDecimal.ONE.negate()) <= 0) {
                throw new IllegalArgumentException(
                        "Yield must be greater than -100%"
                );
            }

            if (i > 0 &&
                    node.tenorYears().compareTo(
                            nodes.get(i - 1).tenorYears()
                    ) <= 0) {
                throw new IllegalArgumentException(
                        "Tenors must be in strictly increasing order"
                );
            }
        }

        this.nodes = List.copyOf(nodes);
    }

    public BigDecimal getYield(BigDecimal tenorYears) {

        if (tenorYears == null ||
                tenorYears.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Requested tenor must be greater than zero"
            );
        }

        // Flat extrapolation below the first node
        if (tenorYears.compareTo(nodes.get(0).tenorYears()) <= 0) {
            return nodes.get(0).annualYield();
        }

        // Flat extrapolation above the last node
        YieldCurveNode lastNode = nodes.get(nodes.size() - 1);

        if (tenorYears.compareTo(lastNode.tenorYears()) >= 0) {
            return lastNode.annualYield();
        }

        // Find the two nodes surrounding the requested tenor
        for (int i = 0; i < nodes.size() - 1; i++) {

            YieldCurveNode lower = nodes.get(i);
            YieldCurveNode upper = nodes.get(i + 1);

            if (tenorYears.compareTo(lower.tenorYears()) >= 0 &&
                    tenorYears.compareTo(upper.tenorYears()) <= 0) {

                BigDecimal tenorDifference =
                        upper.tenorYears().subtract(lower.tenorYears());

                BigDecimal requestedDifference =
                        tenorYears.subtract(lower.tenorYears());

                BigDecimal yieldDifference =
                        upper.annualYield().subtract(lower.annualYield());

                BigDecimal interpolatedChange =
                        yieldDifference.multiply(
                                requestedDifference, MC
                        ).divide(tenorDifference, MC);

                return lower.annualYield().add(interpolatedChange);
            }
        }

        throw new IllegalStateException("Unable to interpolate yield");
    }

    public List<YieldCurveNode> getNodes() {
        return nodes;
    }
}
