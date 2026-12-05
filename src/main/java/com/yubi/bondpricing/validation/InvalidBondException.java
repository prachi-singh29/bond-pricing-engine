package com.yubi.bondpricing.validation;

public class InvalidBondException extends RuntimeException {

    public InvalidBondException(String message) {
        super(message);
    }
}