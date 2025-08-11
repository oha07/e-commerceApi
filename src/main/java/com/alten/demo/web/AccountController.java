package com.alten.demo.web;

import com.alten.demo.entities.Customer;
import com.alten.demo.repository.CustomerRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

@RestController
@RequestMapping("/account")
@RequiredArgsConstructor
public class AccountController {
    private static final Logger log =  LoggerFactory.getLogger(AccountController.class);

    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;



    @Operation(summary = "Créer un nouveau compte utilisateur")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Compte créé avec succès"),
            @ApiResponse(responseCode = "400", description = "Un compte avec cet email existe déjà")
    })
    @PostMapping
    public ResponseEntity<?> createAccount(@RequestBody Customer customer) {
        // je vérifie si l'email existe déjà
        Optional<Customer> customerExist = customerRepository.findByEmail(customer.getEmail());

        if (customerExist.isPresent()) {
            log.warn("Tentative de création de compte avec un email déjà existant : {}", customer.getEmail());
            return ResponseEntity
                    .status(400)
                    .body("Un compte avec cet email existe déjà.");
        }

        customer.setPassword(passwordEncoder.encode(customer.getPassword()));

        Customer saved = customerRepository.save(customer);
        log.info("Nouveau compte créé avec succès pour l'email : {}", saved.getEmail());
        return ResponseEntity.status(201).body(saved); // 201 Created
    }
}