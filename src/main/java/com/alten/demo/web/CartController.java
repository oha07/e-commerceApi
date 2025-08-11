package com.alten.demo.web;

import com.alten.demo.entities.CartItem;
import com.alten.demo.entities.Customer;
import com.alten.demo.entities.Product;
import com.alten.demo.exception.CustomerNotFoundException;
import com.alten.demo.exception.ProductNotFoundException;
import com.alten.demo.repository.CartItemRepository;
import com.alten.demo.repository.CustomerRepository;
import com.alten.demo.repository.ProductRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/cart")
public class CartController {

    private static final Logger log = LoggerFactory.getLogger(CartController.class);

    private final CartItemRepository cartRepo;
    private final CustomerRepository customerRepo;
    private final ProductRepository productRepo;

    public CartController(CartItemRepository cartRepo, CustomerRepository customerRepo, ProductRepository productRepo) {
        this.cartRepo = cartRepo;
        this.customerRepo = customerRepo;
        this.productRepo = productRepo;
    }

    @Operation(summary = "Ajoute un produit au panier de l'utilisateur connecté")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Produit ajouté au panier"),
            @ApiResponse(responseCode = "404", description = "Utilisateur ou produit non trouvé")
    })
    @PostMapping("/add")
    public ResponseEntity<String> addToCart(@RequestParam Long productId, @RequestParam int quantity) {
        String email = getCurrentUserEmail();
        log.info("Demande d'ajout au panier par l'utilisateur '{}', produitId={}, quantité={}", email, productId, quantity);

        try {
            Customer customer = getCurrentCustomer();

            Product product = productRepo.findById(productId)
                    .orElseThrow(() -> {
                        log.warn("Produit non trouvé avec id '{}'", productId);
                        return new ProductNotFoundException("Produit non trouvé");
                    });

            CartItem item = CartItem.builder()
                    .customer(customer)
                    .product(product)
                    .quantity(quantity)
                    .build();

            cartRepo.save(item);
            log.info("Produit ajouté au panier avec succès pour l'utilisateur '{}', produitId={}", email, productId);

            return ResponseEntity.ok("Produit ajouté au panier");
        }catch (RuntimeException e) {
            log.error("Erreur lors de l'ajout au panier : {}", e.getMessage());

            if (e instanceof ProductNotFoundException) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Produit non trouvé");
            }

            if (e.getMessage().startsWith("Utilisateur non trouvé")) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Utilisateur non trouvé");
            }

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Erreur interne");
        }
    }

    @Operation(summary = "Récupère la liste des produits dans le panier de l'utilisateur connecté")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste des articles du panier retournée avec succès")
    })
    @GetMapping
    public ResponseEntity<List<CartItem>> getCart() {
        String email = getCurrentUserEmail();
        log.info("Récupération du panier pour l'utilisateur '{}'", email);
        List<CartItem> items = cartRepo.findByCustomerEmail(email);
        return ResponseEntity.ok(items);
    }

    private String getCurrentUserEmail() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof UserDetails) {
            return ((UserDetails) principal).getUsername();
        } else {
            return principal.toString();
        }
    }

    /**
     * Récupère l'utilisateur connecté à partir du SecurityContextHolder.
     * @return Customer trouvé en base
     * @throws CustomerNotFoundException si aucun utilisateur n'est trouvé
     */
    public Customer getCurrentCustomer() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        log.debug("Récupération de l'utilisateur connecté avec l'email : {}", email);
        return customerRepo.findByEmail(email)
                .orElseThrow(() -> {
                    log.error("Utilisateur connecté non trouvé en base, email={}", email);
                    return new CustomerNotFoundException("Utilisateur non trouvé");
                });
    }
}