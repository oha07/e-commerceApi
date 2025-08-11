package com.alten.demo.exception;

public class CustomerNotFoundException extends RuntimeException {
        public CustomerNotFoundException(String email) {
            super("Utilisateur non trouvé avec l'email : " + email);
        }
}
