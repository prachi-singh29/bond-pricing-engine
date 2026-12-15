
package com.prachi.bondpricing.schedule;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CashFlow(

        LocalDate accrualStartDate,

        LocalDate accrualEndDate,

        LocalDate paymentDate,

        BigDecimal couponAmount,

        BigDecimal principalAmount

) {

    public BigDecimal totalAmount() {
        return couponAmount.add(principalAmount);
    }
}
