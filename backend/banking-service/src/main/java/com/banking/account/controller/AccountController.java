package com.banking.account.controller;

import com.banking.account.dto.AccountRequest;
import com.banking.account.dto.AccountResponse;
import com.banking.account.dto.MoneyRequest;
import com.banking.account.dto.TransactionResponse;
import com.banking.account.service.AccountService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    // GET /api/accounts  (only the accounts of the logged in customer)
    @GetMapping
    public List<AccountResponse> getMyAccounts(@AuthenticationPrincipal Jwt jwt) {
        Long customerId = customerId(jwt);
        return accountService.getByCustomer(customerId, customerId);
    }

    // GET /api/accounts/1
    @GetMapping("/{id}")
    public AccountResponse getById(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return accountService.getById(id, customerId(jwt));
    }

    // GET /api/accounts/customer/1
    @GetMapping("/customer/{customerId}")
    public List<AccountResponse> getByCustomer(@PathVariable Long customerId,
                                               @AuthenticationPrincipal Jwt jwt) {
        return accountService.getByCustomer(customerId, customerId(jwt));
    }

    // POST /api/accounts
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AccountResponse create(@Valid @RequestBody AccountRequest request,
                                  @AuthenticationPrincipal Jwt jwt) {
        return accountService.create(request, customerId(jwt), jwt.getTokenValue());
    }

    // POST /api/accounts/1/deposit  {"amount": 500}
    @PostMapping("/{id}/deposit")
    public AccountResponse deposit(@PathVariable Long id,
                                   @Valid @RequestBody MoneyRequest request,
                                   @AuthenticationPrincipal Jwt jwt) {
        return accountService.deposit(id, request.getAmount(), customerId(jwt));
    }

    // POST /api/accounts/1/withdraw  {"amount": 200}
    @PostMapping("/{id}/withdraw")
    public AccountResponse withdraw(@PathVariable Long id,
                                    @Valid @RequestBody MoneyRequest request,
                                    @AuthenticationPrincipal Jwt jwt) {
        return accountService.withdraw(id, request.getAmount(), customerId(jwt));
    }

    // GET /api/accounts/1/transactions
    @GetMapping("/{id}/transactions")
    public List<TransactionResponse> getTransactions(@PathVariable Long id,
                                                     @AuthenticationPrincipal Jwt jwt) {
        return accountService.getTransactions(id, customerId(jwt));
    }

    // DELETE /api/accounts/1
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        accountService.delete(id, customerId(jwt));
    }

    // The JWT contains the id of the logged in customer.
    private Long customerId(Jwt jwt) {
        Number value = jwt.getClaim("customerId");
        return value.longValue();
    }
}
