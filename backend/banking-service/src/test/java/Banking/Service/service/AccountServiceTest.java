package Banking.Service.service;

import Banking.Service.client.CustomerClient;
import Banking.Service.dto.AccountResponse;
import Banking.Service.entity.Account;
import Banking.Service.entity.Transaction;
import Banking.Service.exception.AccountAccessDeniedException;
import Banking.Service.exception.InsufficientBalanceException;
import Banking.Service.repository.AccountRepository;
import Banking.Service.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AccountServiceTest {

    private AccountRepository accountRepository;
    private TransactionRepository transactionRepository;
    private AccountService accountService;

    @BeforeEach
    void setUp() {
        accountRepository = mock(AccountRepository.class);
        transactionRepository = mock(TransactionRepository.class);
        CustomerClient customerClient = mock(CustomerClient.class);

        accountService = new AccountService(accountRepository, transactionRepository, customerClient);

        when(accountRepository.save(any(Account.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void depositAddsMoneyAndSavesTransaction() {
        when(accountRepository.findById(1L)).thenReturn(Optional.of(account(1L, 1L, "1000.00")));

        AccountResponse response = accountService.deposit(1L, new BigDecimal("500.00"), 1L);

        assertEquals(new BigDecimal("1500.00"), response.getBalance());
        verify(transactionRepository).save(any(Transaction.class));
    }

    @Test
    void withdrawSubtractsMoney() {
        when(accountRepository.findById(1L)).thenReturn(Optional.of(account(1L, 1L, "1000.00")));

        AccountResponse response = accountService.withdraw(1L, new BigDecimal("250.00"), 1L);

        assertEquals(new BigDecimal("750.00"), response.getBalance());
    }

    @Test
    void withdrawMoreThanBalanceFails() {
        when(accountRepository.findById(1L)).thenReturn(Optional.of(account(1L, 1L, "100.00")));

        assertThrows(InsufficientBalanceException.class,
                () -> accountService.withdraw(1L, new BigDecimal("500.00"), 1L));
    }

    @Test
    void cannotUseAnotherCustomersAccount() {
        when(accountRepository.findById(1L)).thenReturn(Optional.of(account(1L, 1L, "1000.00")));

        assertThrows(AccountAccessDeniedException.class,
                () -> accountService.deposit(1L, new BigDecimal("100.00"), 99L));
    }

    private Account account(Long id, Long customerId, String balance) {
        Account account = new Account();
        account.setId(id);
        account.setCustomerId(customerId);
        account.setAccountNumber("ACC00000001");
        account.setAccountType("SAVINGS");
        account.setBalance(new BigDecimal(balance));
        return account;
    }
}
