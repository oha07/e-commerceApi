package com.alten.demo.web;


import com.alten.demo.entities.Product;
import com.alten.demo.repository.ProductRepository;
import com.alten.demo.services.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ProductRestControler {

    private static final Logger log = LoggerFactory.getLogger(ProductRestControler.class);
    private final ProductRepository productRepository;
    private final ProductService productService;

    public ProductRestControler(ProductRepository productRepository, ProductService productService) {
        this.productRepository = productRepository;
        this.productService = productService;
    }

    @Operation(summary = "Liste tous les produits")
    @ApiResponse(responseCode = "200", description = "Liste des produits retournée avec succès")
    @GetMapping("/products")
    public ResponseEntity<List<Product>> products() {
        List<Product> allProducts = productRepository.findAll();
        log.info("Récupération de la liste des produits, count={}", allProducts.size());
        return ResponseEntity.ok(allProducts);
    }

    @Operation(summary = "Récupère un produit par son ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Produit trouvé"),
            @ApiResponse(responseCode = "404", description = "Produit non trouvé")
    })
    @GetMapping("/product/{id}")
    public ResponseEntity<Product> productById(@PathVariable Long id) {
        return productRepository.findById(id)
                .map(product -> {
                    log.info("Produit trouvé avec id={}", id);
                    return ResponseEntity.ok(product);
                })
                .orElseGet(() -> {
                    log.warn("Produit non trouvé avec id={}", id);
                    return ResponseEntity.notFound().build();
                });
    }

    @Operation(summary = "Créer un nouveau produit (admin uniquement)")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Produit créé"),
            @ApiResponse(responseCode = "403", description = "Accès refusé")
    })
    @PreAuthorize("authentication.name == 'admin@admin.com'")
    @PostMapping("/products")
    public ResponseEntity<?> createProduct(@RequestBody Product product) {
        try {
            Product savedProduct = productService.createProduct(product);
            log.info("Produit créé avec succès, id={}, nom={}", savedProduct.getId(), savedProduct.getName());
            return ResponseEntity.status(201).body(savedProduct);
        } catch (IllegalArgumentException e) {
            log.warn("Erreur création produit : {}", e.getMessage());
            return ResponseEntity.status(400).body(e.getMessage());  // 400 Bad Request(Conflict pour doublon)
        }
    }

    @Operation(summary = "Modifier un produit (admin uniquement)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Produit modifié"),
            @ApiResponse(responseCode = "404", description = "Produit non trouvé"),
            @ApiResponse(responseCode = "403", description = "Accès refusé")
    })
    @PreAuthorize("authentication.name == 'admin@admin.com'")
    @PutMapping("/products/{id}")
    public ResponseEntity<Product> updateProduct(@PathVariable Long id, @RequestBody Product product) {
        return productRepository.findById(id)
                .map(existingProduct -> {
                    product.setId(id);
                    Product updated = productRepository.save(product);
                    log.info("Produit modifié avec succès, id={}", id);
                    return ResponseEntity.ok(updated);
                })
                .orElseGet(() -> {
                    log.warn("Tentative de modification sur produit inexistant, id={}", id);
                    return ResponseEntity.notFound().build();
                });
    }

    @Operation(summary = "Supprimer un produit (admin uniquement)")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Produit supprimé"),
            @ApiResponse(responseCode = "404", description = "Produit non trouvé"),
            @ApiResponse(responseCode = "403", description = "Accès refusé")
    })
    @PreAuthorize("authentication.name == 'admin@admin.com'")
    @DeleteMapping("/products/{id}")
    public ResponseEntity<String> deleteProduct(@PathVariable Long id) {
        try {
            if (!productRepository.existsById(id)) {
                return ResponseEntity.status(404).body("Produit non trouvé avec l'id " + id);
            }
            productRepository.deleteById(id);
            return ResponseEntity.ok("Produit supprimé avec succès, id=" + id);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Erreur lors de la suppression du produit");
        }
    }

}
