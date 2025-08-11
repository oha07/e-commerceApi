package com.alten.demo.services;

import com.alten.demo.entities.Product;
import com.alten.demo.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    public Product createProduct(Product product) {
        if (productRepository.findByCode(product.getCode()).isPresent()) {
            throw new IllegalArgumentException("Un produit avec ce code existe déjà.");
        }

        return productRepository.save(product);
    }
}
