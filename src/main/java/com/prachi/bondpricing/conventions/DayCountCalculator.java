
package com.prachi.bondpricing.conventions;

import com.prachi.bondpricing.model.DayCountConvention;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class DayCountCalculator {

    private static final int PRECISION = 18;

    public BigDecimal calculate(
            LocalDate startDate,
            LocalDate endDate,
            DayCountConvention convention) {

        if (startDate == null || endDate == null || convention == null) {
            throw new IllegalArgumentException(
                    "Dates and day-count convention are required"
            );
        }

        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException(
                    "End date cannot be before start date"
            );
        }

        return switch (convention) {

            case ACTUAL_360 -> actual360(startDate, endDate);

            case ACTUAL_365 -> actual365(startDate, endDate);

            case ACTUAL_ACTUAL -> actualActualISDA(startDate, endDate);

            case THIRTY_360 -> thirty360US(startDate, endDate);
        };
    }

    // ACTUAL/360
    private BigDecimal actual360(LocalDate start, LocalDate end) {

        long actualDays = ChronoUnit.DAYS.between(start, end);

        return BigDecimal.valueOf(actualDays)
                .divide(BigDecimal.valueOf(360), PRECISION,
                        RoundingMode.HALF_EVEN);
    }

    // ACTUAL/365 FIXED
    private BigDecimal actual365(LocalDate start, LocalDate end) {

        long actualDays = ChronoUnit.DAYS.between(start, end);

        return BigDecimal.valueOf(actualDays)
                .divide(BigDecimal.valueOf(365), PRECISION,
                        RoundingMode.HALF_EVEN);
    }

    // ACTUAL/ACTUAL ISDA
    private BigDecimal actualActualISDA(
            LocalDate start, LocalDate end) {

        BigDecimal yearFraction = BigDecimal.ZERO;
        LocalDate current = start;

        while (current.isBefore(end)) {

            LocalDate nextYear = LocalDate.of(
                    current.getYear() + 1, 1, 1
            );

            LocalDate segmentEnd =
                    end.isBefore(nextYear) ? end : nextYear;

            long days = ChronoUnit.DAYS.between(
                    current, segmentEnd
            );

            int daysInYear =
                    current.isLeapYear() ? 366 : 365;

            BigDecimal fraction = BigDecimal.valueOf(days)
                    .divide(BigDecimal.valueOf(daysInYear),
                            PRECISION, RoundingMode.HALF_EVEN);

            yearFraction = yearFraction.add(fraction);

            current = segmentEnd;
        }

        return yearFraction;
    }

    // 30/360 US (NASD)
    private BigDecimal thirty360US(
            LocalDate start, LocalDate end) {

        int startDay = start.getDayOfMonth();
        int endDay = end.getDayOfMonth();

        // February end-date adjustments
        if (isLastDayOfFebruary(start)) {
            startDay = 30;
        }

        if (isLastDayOfFebruary(start)
                && isLastDayOfFebruary(end)) {
            endDay = 30;
        }

        // 31st-day adjustments
        if (startDay == 31) {
            startDay = 30;
        }

        if (endDay == 31 && startDay == 30) {
            endDay = 30;
        }

        int days360 =
                (end.getYear() - start.getYear()) * 360
                        + (end.getMonthValue() - start.getMonthValue()) * 30
                        + (endDay - startDay);

        return BigDecimal.valueOf(days360)
                .divide(BigDecimal.valueOf(360),
                        PRECISION, RoundingMode.HALF_EVEN);
    }

    private boolean isLastDayOfFebruary(LocalDate date) {

        return date.getMonthValue() == 2
                && date.getDayOfMonth() == date.lengthOfMonth();
    }
}
