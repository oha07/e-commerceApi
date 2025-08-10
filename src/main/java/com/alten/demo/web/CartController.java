package com.alten.demo.web;

import com.alten.demo.entities.CartItem;
import com.alten.demo.entities.Customer;
import com.alten.demo.entities.Product;
import com.alten.demo.repository.CartItemRepository;
import com.alten.demo.repository.CustomerRepository;
import com.alten.demo.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {
    private final CartItemRepository cartRepo;
    private final CustomerRepository customerRepo;
    private final ProductRepository productRepo;

    @PostMapping("/add")
    public ResponseEntity<?> addToCart(@RequestParam String email,
                                       @RequestParam Long productId,
                                       @RequestParam int quantity) {
        Customer customer = customerRepo.findByEmail(email).orElseThrow();
        Product product = productRepo.findById(productId).orElseThrow();

        CartItem item = CartItem.builder()
                .customer(customer)
                .product(product)
                .quantity(quantity)
                .build();
        cartRepo.save(item);
        return ResponseEntity.ok("Ajouté au panier");
    }

    @GetMapping("/{email}")
    public List<CartItem> getCart(@PathVariable String email) {
        return cartRepo.findByCustomerEmail(email);
    }
}