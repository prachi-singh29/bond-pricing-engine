
package com.prachi.bondpricing.schedule;

import com.prachi.bondpricing.conventions.DayCountCalculator;
import com.prachi.bondpricing.model.Bond;
import com.prachi.bondpricing.validation.BondValidator;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class CashFlowScheduleGenerator {

    private static final int PRECISION = 12;

    private final DayCountCalculator dayCountCalculator;
    private final BondValidator bondValidator;

    public CashFlowScheduleGenerator(
            DayCountCalculator dayCountCalculator,
            BondValidator bondValidator) {

        this.dayCountCalculator = dayCountCalculator;
        this.bondValidator = bondValidator;
    }

    public List<CashFlow> generate(Bond bond) {

        bondValidator.validate(bond);

        List<CashFlow> cashFlows = new ArrayList<>();

        int monthsBetweenPayments =
                12 / bond.couponFrequency().getPaymentsPerYear();

        LocalDate accrualStart = bond.issueDate();

        while (accrualStart.isBefore(bond.maturityDate())) {

            LocalDate nextPayment =
                    accrualStart.plusMonths(monthsBetweenPayments);

            LocalDate accrualEnd =
                    nextPayment.isAfter(bond.maturityDate())
                            ? bond.maturityDate()
                            : nextPayment;

            // Calculate year fraction
            BigDecimal yearFraction =
                    dayCountCalculator.calculate(
                            accrualStart,
                            accrualEnd,
                            bond.dayCountConvention()
                    );

            // Calculate coupon amount
            BigDecimal couponAmount =
                    bond.faceValue()
                            .multiply(bond.couponRate())
                            .multiply(yearFraction)
                            .setScale(PRECISION, RoundingMode.HALF_EVEN);

            // Principal is repaid only at maturity
            BigDecimal principalAmount =
                    accrualEnd.equals(bond.maturityDate())
                            ? bond.faceValue()
                            : BigDecimal.ZERO;

            CashFlow cashFlow = new CashFlow(
                    accrualStart,
                    accrualEnd,
                    accrualEnd,
                    couponAmount,
                    principalAmount
            );

            cashFlows.add(cashFlow);

            accrualStart = accrualEnd;
        }

        return List.copyOf(cashFlows);
    }
}
