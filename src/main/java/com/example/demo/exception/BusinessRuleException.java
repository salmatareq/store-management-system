package com.example.demo.exception;

public class BusinessRuleException extends RuntimeException {

    public BusinessRuleException(String msg) {
        super(msg);
    }
}
