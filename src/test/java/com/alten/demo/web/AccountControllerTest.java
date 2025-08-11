package com.alten.demo.web;

import com.alten.demo.entities.Customer;
import com.alten.demo.repository.CustomerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AccountControllerTest {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AccountController accountController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void createAccount_shouldReturn400_whenEmailExists() {
        Customer inputCustomer = new Customer();
        inputCustomer.setEmail("test@example.com");
        inputCustomer.setPassword("password");

        when(customerRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(new Customer()));

        ResponseEntity<?> response = accountController.createAccount(inputCustomer);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Un compte avec cet email existe déjà.", response.getBody());

        verify(customerRepository, never()).save(any());
        verify(passwordEncoder, never()).encode(any());
    }

    @Test
    void createAccount_shouldCreateUser_whenEmailNotExists() {
        Customer inputCustomer = new Customer();
        inputCustomer.setEmail("new@example.com");
        inputCustomer.setPassword("password");

        Customer savedCustomer = new Customer();
        savedCustomer.setEmail("new@example.com");
        savedCustomer.setPassword("encodedPassword");

        when(customerRepository.findByEmail("new@example.com"))
                .thenReturn(Optional.empty());
        when(passwordEncoder.encode("password"))
                .thenReturn("encodedPassword");
        when(customerRepository.save(any(Customer.class)))
                .thenReturn(savedCustomer);

        ResponseEntity<?> response = accountController.createAccount(inputCustomer);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(savedCustomer, response.getBody());

        verify(passwordEncoder).encode("password");
        verify(customerRepository).save(any(Customer.class));
    }
}