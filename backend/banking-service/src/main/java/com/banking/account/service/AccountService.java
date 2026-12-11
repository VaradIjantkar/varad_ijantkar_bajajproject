package com.banking.account.service;

import com.banking.account.client.CustomerClient;
import com.banking.account.dto.AccountRequest;
import com.banking.account.dto.AccountResponse;
import com.banking.account.dto.TransactionResponse;
import com.banking.account.entity.Account;
import com.banking.account.entity.Transaction;
import com.banking.account.exception.AccountAccessDeniedException;
import com.banking.account.exception.AccountNotFoundException;
import com.banking.account.exception.CustomerNotFoundException;
import com.banking.account.exception.InsufficientBalanceException;
import com.banking.account.repository.AccountRepository;
import com.banking.account.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;

@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final CustomerClient customerClient;
    private final Random random = new Random();

    public AccountService(AccountRepository accountRepository,
                          TransactionRepository transactionRepository,
                          CustomerClient customerClient) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.customerClient = customerClient;
    }

    public List<AccountResponse> getByCustomer(Long customerId, Long loggedInCustomerId) {
        checkCustomer(customerId, loggedInCustomerId);
        return accountRepository.findByCustomerId(customerId).stream().map(AccountResponse::from).toList();
    }

    public AccountResponse getById(Long id, Long loggedInCustomerId) {
        Account account = findOwnedAccount(id, loggedInCustomerId);
        return AccountResponse.from(account);
    }

    @Transactional
    public AccountResponse create(AccountRequest request, Long loggedInCustomerId, String token) {
        if (!request.getCustomerId().equals(loggedInCustomerId)) {
            throw new AccountAccessDeniedException();
        }

        // Ask customer-service (with the same token) if this customer really exists.
        if (!customerClient.customerExists(request.getCustomerId(), token)) {
            throw new CustomerNotFoundException(request.getCustomerId());
        }

        Account account = new Account();
        account.setAccountNumber(generateAccountNumber());
        account.setCustomerId(request.getCustomerId());
        account.setAccountType(request.getAccountType());
        account.setBalance(request.getInitialDeposit() == null ? BigDecimal.ZERO : request.getInitialDeposit());
        account.setCreatedAt(LocalDateTime.now());

        Account saved = accountRepository.save(account);
        return AccountResponse.from(saved);
    }

    @Transactional
    public AccountResponse deposit(Long id, BigDecimal amount, Long loggedInCustomerId) {
        Account account = findOwnedAccount(id, loggedInCustomerId);
        account.setBalance(account.getBalance().add(amount));
        Account saved = accountRepository.save(account);

        saveTransaction(saved, "DEPOSIT", amount);
        return AccountResponse.from(saved);
    }

    @Transactional
    public AccountResponse withdraw(Long id, BigDecimal amount, Long loggedInCustomerId) {
        Account account = findOwnedAccount(id, loggedInCustomerId);

        if (account.getBalance().compareTo(amount) < 0) {
            throw new InsufficientBalanceException(account.getAccountNumber());
        }

        account.setBalance(account.getBalance().subtract(amount));
        Account saved = accountRepository.save(account);

        saveTransaction(saved, "WITHDRAW", amount);
        return AccountResponse.from(saved);
    }

    public List<TransactionResponse> getTransactions(Long id, Long loggedInCustomerId) {
        findOwnedAccount(id, loggedInCustomerId);
        return transactionRepository.findByAccountIdOrderByCreatedAtDesc(id)
                .stream()
                .map(TransactionResponse::from)
                .toList();
    }

    @Transactional
    public void delete(Long id, Long loggedInCustomerId) {
        Account account = findOwnedAccount(id, loggedInCustomerId);
        accountRepository.delete(account);
    }

    private Account findOwnedAccount(Long id, Long loggedInCustomerId) {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new AccountNotFoundException(id));

        if (!account.getCustomerId().equals(loggedInCustomerId)) {
            throw new AccountAccessDeniedException();
        }

        return account;
    }

    private void checkCustomer(Long customerId, Long loggedInCustomerId) {
        if (!customerId.equals(loggedInCustomerId)) {
            throw new AccountAccessDeniedException();
        }
    }

    private void saveTransaction(Account account, String type, BigDecimal amount) {
        Transaction transaction = new Transaction();
        transaction.setAccountId(account.getId());
        transaction.setType(type);
        transaction.setAmount(amount);
        transaction.setBalanceAfter(account.getBalance());
        transaction.setCreatedAt(LocalDateTime.now());
        transactionRepository.save(transaction);
    }

    // Example account number: ACC48219375
    private String generateAccountNumber() {
        String number;
        do {
            number = "ACC" + (10000000 + random.nextInt(90000000));
        } while (accountRepository.existsByAccountNumber(number));
        return number;
    }
}
