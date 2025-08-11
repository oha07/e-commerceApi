package com.alten.demo.web;

import com.alten.demo.entities.CartItem;
import com.alten.demo.entities.Customer;
import com.alten.demo.entities.Product;
import com.alten.demo.repository.CartItemRepository;
import com.alten.demo.repository.CustomerRepository;
import com.alten.demo.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CartControllerTest {
    @Mock
    private CartItemRepository cartRepo;

    @Mock
    private CustomerRepository customerRepo;

    @Mock
    private ProductRepository productRepo;

    @InjectMocks
    private CartController cartController;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private Authentication authentication;

    @Mock
    private UserDetails userDetails;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        // Setup SecurityContextHolder mock
        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);
    }

    private void mockCurrentUserEmail(String email) {
        when(authentication.getPrincipal()).thenReturn(userDetails);
        when(userDetails.getUsername()).thenReturn(email);
        when(authentication.getName()).thenReturn(email);  // Important pour getCurrentCustomer()
    }

    @Test
    void addToCart_shouldReturnNotFound_whenCustomerNotFound() {
        mockCurrentUserEmail("user@example.com");
        when(customerRepo.findByEmail("user@example.com")).thenReturn(Optional.empty());

        ResponseEntity<String> response = cartController.addToCart(1L, 2);

        assertEquals(404, response.getStatusCodeValue());
        assertEquals("Utilisateur non trouvé", response.getBody());

        verify(cartRepo, never()).save(any());
    }

    @Test
    void addToCart_shouldReturnNotFound_whenProductNotFound() {
        mockCurrentUserEmail("user@example.com");
        Customer customer = new Customer();
        when(customerRepo.findByEmail("user@example.com")).thenReturn(Optional.of(customer));
        when(productRepo.findById(1L)).thenReturn(Optional.empty());

        ResponseEntity<String> response = cartController.addToCart(1L, 2);

        assertEquals(404, response.getStatusCodeValue());
        assertEquals("Produit non trouvé", response.getBody());

        verify(cartRepo, never()).save(any());
    }

    @Test
    void addToCart_shouldAddItem_whenCustomerAndProductFound() {
        mockCurrentUserEmail("user@example.com");
        Customer customer = Customer.builder().email("user@example.com").build();
        Product product = Product.builder().id(1L).build();

        when(customerRepo.findByEmail("user@example.com")).thenReturn(Optional.of(customer));
        when(productRepo.findById(1L)).thenReturn(Optional.of(product));
        when(cartRepo.save(any(CartItem.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ResponseEntity<String> response = cartController.addToCart(1L, 2);

        assertEquals(200, response.getStatusCodeValue());
        assertEquals("Produit ajouté au panier", response.getBody());

        verify(cartRepo, times(1)).save(any(CartItem.class));
    }

    @Test
    void getCart_shouldReturnListOfCartItems() {
        mockCurrentUserEmail("user@example.com");

        CartItem item1 = CartItem.builder().quantity(1).build();
        CartItem item2 = CartItem.builder().quantity(2).build();

        when(cartRepo.findByCustomerEmail("user@example.com")).thenReturn(List.of(item1, item2));

        ResponseEntity<List<CartItem>> response = cartController.getCart();

        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().size());
    }
}