package com.prachi.bondpricing.validation;

import com.prachi.bondpricing.model.Bond;

import java.math.BigDecimal;

public class BondValidator {

    public void validate(Bond bond) {

        if (bond == null) {
            throw new InvalidBondException("Bond cannot be null");
        }

        // Validate face value
        if (bond.faceValue() == null ||
                bond.faceValue().compareTo(BigDecimal.ZERO) <= 0) {

            throw new InvalidBondException(
                    "Face value must be greater than zero"
            );
        }

        // Validate coupon rate
        if (bond.couponRate() == null ||
                bond.couponRate().compareTo(BigDecimal.ZERO) < 0) {

            throw new InvalidBondException(
                    "Coupon rate cannot be null or negative"
            );
        }

        // Validate dates
        if (bond.issueDate() == null || bond.maturityDate() == null) {
            throw new InvalidBondException(
                    "Issue date and maturity date are required"
            );
        }

        if (!bond.maturityDate().isAfter(bond.issueDate())) {
            throw new InvalidBondException(
                    "Maturity date must be after issue date"
            );
        }

        // Validate coupon frequency
        if (bond.couponFrequency() == null) {
            throw new InvalidBondException(
                    "Coupon frequency is required"
            );
        }

        // Validate day-count convention
        if (bond.dayCountConvention() == null) {
            throw new InvalidBondException(
                    "Day-count convention is required"
            );
        }
    }
}