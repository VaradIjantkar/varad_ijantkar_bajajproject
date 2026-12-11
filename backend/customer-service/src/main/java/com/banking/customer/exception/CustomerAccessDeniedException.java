package com.banking.customer.exception;

public class CustomerAccessDeniedException extends RuntimeException {

    public CustomerAccessDeniedException() {
        super("You are not allowed to access this customer");
    }
}
