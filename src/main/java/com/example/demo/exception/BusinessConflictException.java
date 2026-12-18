package com.example.demo.exception;

public class BusinessConflictException extends RuntimeException {

    public BusinessConflictException(String msg) {
        super(msg);
    }
}
