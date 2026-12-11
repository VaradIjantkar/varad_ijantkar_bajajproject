package com.banking.customer.dto;

// Sent back after a successful signup or login.
public class AuthResponse {

    private String token;
    private CustomerResponse customer;

    public AuthResponse(String token, CustomerResponse customer) {
        this.token = token;
        this.customer = customer;
    }

    public String getToken() {
        return token;
    }

    public CustomerResponse getCustomer() {
        return customer;
    }
}
