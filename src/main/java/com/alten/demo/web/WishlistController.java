package com.alten.demo.web;

import com.alten.demo.entities.Customer;
import com.alten.demo.entities.Product;
import com.alten.demo.entities.WishlistItem;
import com.alten.demo.exception.ProductNotFoundException;
import com.alten.demo.repository.CustomerRepository;
import com.alten.demo.repository.ProductRepository;
import com.alten.demo.repository.WishlistItemRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/wishlist")
public class WishlistController {

    private static final Logger log = LoggerFactory.getLogger(WishlistController.class);

    private final WishlistItemRepository wishlistRepo;
    private final CustomerRepository customerRepo;
    private final ProductRepository productRepo;

    public WishlistController(WishlistItemRepository wishlistRepo,
                              CustomerRepository customerRepo,
                              ProductRepository productRepo) {
        this.wishlistRepo = wishlistRepo;
        this.customerRepo = customerRepo;
        this.productRepo = productRepo;
    }

    /**
     * Récupère l'utilisateur connecté à partir du SecurityContextHolder.
     * @return Customer trouvé en base
     * @throws RuntimeException si aucun utilisateur n'est trouvé
     */
    public Customer getCurrentCustomer() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        log.debug("Récupération de l'utilisateur connecté avec l'email : {}", email);
        return customerRepo.findByEmail(email)
                .orElseThrow(() -> {
                    log.error("Utilisateur connecté non trouvé en base, email={}", email);
                    return new RuntimeException("Utilisateur non trouvé");
                });
    }

    @Operation(summary = "Ajoute un produit à la liste d'envie de l'utilisateur connecté")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Produit ajouté à la liste d'envie"),
            @ApiResponse(responseCode = "400", description = "Produit déjà dans la liste d'envie"),
            @ApiResponse(responseCode = "404", description = "Produit non trouvé")
    })
    @PostMapping("/add")
    public ResponseEntity<?> addToWishlist(@RequestParam Long productId) {
        log.info("Tentative d'ajout du produit {} à la wishlist", productId);

        Customer customer = getCurrentCustomer();
        try {
            Product product = productRepo.findById(productId)
                    .orElseThrow(() -> new ProductNotFoundException("Produit non trouvé"));

            boolean exists = wishlistRepo.findByCustomerEmail(customer.getEmail())
                    .stream()
                    .anyMatch(item -> item.getProduct().getId().equals(productId));

            if (exists) {
                log.info("Produit déjà dans la liste d'envie, productId={}, email={}", productId, customer.getEmail());
                return ResponseEntity.badRequest().body("Produit déjà dans la liste d'envie");
            }

            wishlistRepo.save(WishlistItem.builder()
                    .customer(customer)
                    .product(product)
                    .build());

            log.info("Produit ajouté à la liste d'envie, productId={}, email={}", productId, customer.getEmail());
            return ResponseEntity.ok("Produit ajouté à la liste d'envie");

        } catch (ProductNotFoundException e) {
            log.warn("Produit introuvable, productId={}", productId);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (Exception e) {
            log.error("Erreur inattendue", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Erreur interne");
        }
    }

    @Operation(summary = "Récupère la liste d'envie de l'utilisateur connecté")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Liste d'envie récupérée avec succès"),
            @ApiResponse(responseCode = "401", description = "Utilisateur non authentifié")
    })
    @GetMapping
    public ResponseEntity<List<WishlistItem>> getWishlist() {
        log.info("Récupération de la wishlist de l'utilisateur connecté");
        Customer customer = getCurrentCustomer();
        List<WishlistItem> wishlist = wishlistRepo.findByCustomerEmail(customer.getEmail());
        log.info("Liste d'envie récupérée, count={}, email={}", wishlist.size(), customer.getEmail());
        return ResponseEntity.ok(wishlist);
    }

    @Operation(summary = "Retire un produit de la liste d'envie de l'utilisateur connecté")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Produit retiré de la liste d'envie"),
            @ApiResponse(responseCode = "404", description = "Produit introuvable dans la liste d'envie"),
            @ApiResponse(responseCode = "401", description = "Utilisateur non authentifié")
    })
    @Transactional
    @DeleteMapping("/remove")
    public ResponseEntity<?> removeFromWishlist(@RequestParam Long productId) {
        log.info("Tentative de suppression du produit {} de la wishlist", productId);

        Customer customer = getCurrentCustomer();
        wishlistRepo.deleteByCustomerEmailAndProductId(customer.getEmail(), productId);

        log.info("Produit retiré de la liste d'envie, productId={}, email={}", productId, customer.getEmail());
        return ResponseEntity.ok("Produit retiré de la liste d'envie");
    }
}


