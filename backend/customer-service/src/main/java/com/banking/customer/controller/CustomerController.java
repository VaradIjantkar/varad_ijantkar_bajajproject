package com.banking.customer.controller;

import com.banking.customer.dto.CustomerRequest;
import com.banking.customer.dto.CustomerResponse;
import com.banking.customer.exception.CustomerAccessDeniedException;
import com.banking.customer.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

// A logged in customer can only read and change his own profile.
@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    // GET /api/customers/1
    @GetMapping("/{id}")
    public CustomerResponse getById(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        checkOwner(id, jwt);
        return customerService.getById(id);
    }

    // PUT /api/customers/1
    @PutMapping("/{id}")
    public CustomerResponse update(@PathVariable Long id,
                                   @Valid @RequestBody CustomerRequest request,
                                   @AuthenticationPrincipal Jwt jwt) {
        checkOwner(id, jwt);
        return customerService.update(id, request);
    }

    // DELETE /api/customers/1
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        checkOwner(id, jwt);
        customerService.delete(id);
    }

    private void checkOwner(Long id, Jwt jwt) {
        Number value = jwt.getClaim("customerId");

        if (value == null || value.longValue() != id) {
            throw new CustomerAccessDeniedException();
        }
    }
}
