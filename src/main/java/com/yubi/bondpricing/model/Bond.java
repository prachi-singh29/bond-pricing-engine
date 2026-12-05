package com.yubi.bondpricing.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record Bond(

        BigDecimal faceValue,

        BigDecimal couponRate,

        LocalDate issueDate,

        LocalDate maturityDate,

        CouponFrequency couponFrequency,

        DayCountConvention dayCountConvention

) {
}