package com.banking.customer.service;

import com.banking.customer.dto.AuthResponse;
import com.banking.customer.dto.LoginRequest;
import com.banking.customer.dto.SignupRequest;
import com.banking.customer.entity.Customer;
import com.banking.customer.exception.EmailAlreadyExistsException;
import com.banking.customer.exception.InvalidCredentialsException;
import com.banking.customer.repository.CustomerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AuthServiceTest {

    private CustomerRepository customerRepository;
    private PasswordEncoder passwordEncoder;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        customerRepository = mock(CustomerRepository.class);
        passwordEncoder = new BCryptPasswordEncoder();
        JwtService jwtService = new JwtService("test-secret-key-for-unit-tests-1234567890", 60000);
        authService = new AuthService(customerRepository, passwordEncoder, jwtService);
    }

    @Test
    void signupSavesHashedPasswordAndReturnsToken() {
        when(customerRepository.existsByEmail(anyString())).thenReturn(false);
        when(customerRepository.save(any(Customer.class))).thenAnswer(invocation -> {
            Customer customer = invocation.getArgument(0);
            customer.setId(10L);
            return customer;
        });

        AuthResponse response = authService.signup(signupRequest());

        assertNotNull(response.getToken());
        assertEquals("new.user@example.com", response.getCustomer().getEmail());

        ArgumentCaptor<Customer> savedCustomer = ArgumentCaptor.forClass(Customer.class);
        verify(customerRepository).save(savedCustomer.capture());

        String storedHash = savedCustomer.getValue().getPasswordHash();
        assertNotEquals("secret123", storedHash);
        assertTrue(passwordEncoder.matches("secret123", storedHash));
    }

    @Test
    void signupFailsWhenEmailAlreadyExists() {
        when(customerRepository.existsByEmail(anyString())).thenReturn(true);

        assertThrows(EmailAlreadyExistsException.class, () -> authService.signup(signupRequest()));
    }

    @Test
    void loginReturnsTokenForCorrectPassword() {
        when(customerRepository.findByEmail(anyString())).thenReturn(Optional.of(existingCustomer()));

        AuthResponse response = authService.login(loginRequest("password123"));

        assertNotNull(response.getToken());
        assertEquals(1L, response.getCustomer().getId());
    }

    @Test
    void loginFailsForWrongPassword() {
        when(customerRepository.findByEmail(anyString())).thenReturn(Optional.of(existingCustomer()));

        assertThrows(InvalidCredentialsException.class, () -> authService.login(loginRequest("wrong")));
    }

    @Test
    void loginFailsForUnknownEmail() {
        when(customerRepository.findByEmail(anyString())).thenReturn(Optional.empty());

        assertThrows(InvalidCredentialsException.class, () -> authService.login(loginRequest("password123")));
    }

    private SignupRequest signupRequest() {
        SignupRequest request = new SignupRequest();
        request.setFirstName("New");
        request.setLastName("User");
        request.setEmail("new.user@example.com");
        request.setPhone("9876543210");
        request.setAddress("Pune");
        request.setPassword("secret123");
        return request;
    }

    private LoginRequest loginRequest(String password) {
        LoginRequest request = new LoginRequest();
        request.setEmail("aarav.sharma@example.com");
        request.setPassword(password);
        return request;
    }

    private Customer existingCustomer() {
        Customer customer = new Customer();
        customer.setId(1L);
        customer.setFirstName("Aarav");
        customer.setLastName("Sharma");
        customer.setEmail("aarav.sharma@example.com");
        customer.setPhone("9876543210");
        customer.setPasswordHash(passwordEncoder.encode("password123"));
        return customer;
    }
}
