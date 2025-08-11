package com.alten.demo.web;

import com.alten.demo.entities.Customer;
import com.alten.demo.entities.Product;
import com.alten.demo.entities.WishlistItem;
import com.alten.demo.repository.CustomerRepository;
import com.alten.demo.repository.ProductRepository;
import com.alten.demo.repository.WishlistItemRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class WishlistControllerTest {

    @Mock
    private WishlistItemRepository wishlistRepo;
    @Mock
    private CustomerRepository customerRepo;
    @Mock
    private ProductRepository productRepo;

    @InjectMocks
    private WishlistController wishlistController;

    private final String userEmail = "user@example.com";
    private Customer customer;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        customer = Customer.builder()
                .id(1L)
                .email(userEmail)
                .build();

        // Mock contexte sécurité pour utilisateur connecté
        UsernamePasswordAuthenticationToken auth =
                new UsernamePasswordAuthenticationToken(userEmail, null);
        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(securityContext);

        when(customerRepo.findByEmail(userEmail)).thenReturn(Optional.of(customer));
    }

    @Test
    void addToWishlist_shouldAddProduct_whenNotPresent() {
        Long productId = 10L;
        Product product = Product.builder().id(productId).name("Produit Test").build();

        when(productRepo.findById(productId)).thenReturn(Optional.of(product));
        when(wishlistRepo.findByCustomerEmail(userEmail)).thenReturn(List.of());

        ResponseEntity<?> response = wishlistController.addToWishlist(productId);

        assertEquals(200, response.getStatusCodeValue());
        assertEquals("Produit ajouté à la liste d'envie", response.getBody());
        verify(wishlistRepo).save(any(WishlistItem.class));
    }

    @Test
    void addToWishlist_shouldReturnBadRequest_whenProductAlreadyInWishlist() {
        Long productId = 10L;
        Product product = Product.builder().id(productId).build();
        WishlistItem existingItem = WishlistItem.builder().product(product).customer(customer).build();

        when(productRepo.findById(productId)).thenReturn(Optional.of(product));
        when(wishlistRepo.findByCustomerEmail(userEmail)).thenReturn(List.of(existingItem));

        ResponseEntity<?> response = wishlistController.addToWishlist(productId);

        assertEquals(400, response.getStatusCodeValue());
        assertEquals("Produit déjà dans la liste d'envie", response.getBody());
        verify(wishlistRepo, never()).save(any());
    }

    @Test
    void addToWishlist_shouldReturn404_whenProductNotFound() {
        Long productId = 999L;
        when(productRepo.findById(productId)).thenReturn(Optional.empty());

        ResponseEntity<?> response = wishlistController.addToWishlist(productId);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Produit non trouvé", response.getBody());
    }


    @Test
    void getWishlist_shouldReturnListOfWishlistItems() {
        WishlistItem item1 = WishlistItem.builder().id(1L).customer(customer).build();
        WishlistItem item2 = WishlistItem.builder().id(2L).customer(customer).build();

        when(wishlistRepo.findByCustomerEmail(userEmail)).thenReturn(List.of(item1, item2));

        ResponseEntity<List<WishlistItem>> response = wishlistController.getWishlist();

        assertEquals(200, response.getStatusCodeValue());
        assertEquals(2, response.getBody().size());
        verify(wishlistRepo).findByCustomerEmail(userEmail);
    }

    @Test
    void removeFromWishlist_shouldDeleteWishlistItem() {
        Long productId = 15L;

        ResponseEntity<?> response = wishlistController.removeFromWishlist(productId);

        assertEquals(200, response.getStatusCodeValue());
        assertEquals("Produit retiré de la liste d'envie", response.getBody());
        verify(wishlistRepo).deleteByCustomerEmailAndProductId(userEmail, productId);
    }

    @Test
    void getCurrentCustomer_shouldThrowException_whenCustomerNotFound() {
        when(customerRepo.findByEmail(userEmail)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class, () -> {
            wishlistController.getCurrentCustomer();
        });
        assertEquals("Utilisateur non trouvé", ex.getMessage());
    }
}