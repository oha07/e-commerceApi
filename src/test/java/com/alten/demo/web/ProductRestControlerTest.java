package com.alten.demo.web;

import com.alten.demo.entities.Product;
import com.alten.demo.repository.ProductRepository;
import com.alten.demo.services.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProductRestControlerTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private ProductService productService;

    @InjectMocks
    private ProductRestControler productRestControler;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void products_shouldReturnAllProducts() {
        Product p1 = Product.builder().id(1L).name("Produit 1").build();
        Product p2 = Product.builder().id(2L).name("Produit 2").build();

        when(productRepository.findAll()).thenReturn(List.of(p1, p2));

        ResponseEntity<List<Product>> response = productRestControler.products();

        assertEquals(200, response.getStatusCodeValue());
        assertEquals(2, response.getBody().size());
        verify(productRepository).findAll();
    }

    @Test
    void productById_shouldReturnProduct_whenFound() {
        Product product = Product.builder().id(1L).name("Produit Test").build();
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        ResponseEntity<Product> response = productRestControler.productById(1L);

        assertEquals(200, response.getStatusCodeValue());
        assertEquals(product, response.getBody());
        verify(productRepository).findById(1L);
    }

    @Test
    void productById_shouldReturnNotFound_whenNotFound() {
        when(productRepository.findById(1L)).thenReturn(Optional.empty());

        ResponseEntity<Product> response = productRestControler.productById(1L);

        assertEquals(404, response.getStatusCodeValue());
        assertNull(response.getBody());
        verify(productRepository).findById(1L);
    }

    @Test
    void createProduct_shouldSaveAndReturnCreated() {
        Product productToSave = Product.builder().name("Nouveau Produit").build();
        Product savedProduct = Product.builder().id(1L).name("Nouveau Produit").build();

        when(productService.createProduct(productToSave)).thenReturn(savedProduct);

        ResponseEntity<?> response = productRestControler.createProduct(productToSave);

        assertEquals(201, response.getStatusCodeValue());
        assertEquals(savedProduct, response.getBody());
        verify(productService).createProduct(productToSave);
    }

    @Test
    void updateProduct_shouldReturnUpdatedProduct_whenFound() {
        Product existingProduct = Product.builder().id(1L).name("Produit Existant").build();
        Product updateInfo = Product.builder().name("Produit Modifié").build();
        Product updatedProduct = Product.builder().id(1L).name("Produit Modifié").build();

        when(productRepository.findById(1L)).thenReturn(Optional.of(existingProduct));
        when(productRepository.save(any(Product.class))).thenReturn(updatedProduct);

        ResponseEntity<Product> response = productRestControler.updateProduct(1L, updateInfo);

        assertEquals(200, response.getStatusCodeValue());
        assertEquals(updatedProduct, response.getBody());
        verify(productRepository).findById(1L);
        verify(productRepository).save(any(Product.class));
    }

    @Test
    void updateProduct_shouldReturnNotFound_whenProductDoesNotExist() {
        Product updateInfo = Product.builder().name("Produit Modifié").build();

        when(productRepository.findById(1L)).thenReturn(Optional.empty());

        ResponseEntity<Product> response = productRestControler.updateProduct(1L, updateInfo);

        assertEquals(404, response.getStatusCodeValue());
        assertNull(response.getBody());
        verify(productRepository).findById(1L);
        verify(productRepository, never()).save(any());
    }

    @Test
    void deleteProduct_shouldDeleteAndReturnOk_whenProductExists() {
        when(productRepository.existsById(1L)).thenReturn(true);

        ResponseEntity<String> response = productRestControler.deleteProduct(1L);

        assertEquals(200, response.getStatusCodeValue());
        assertTrue(response.getBody().contains("Produit supprimé"));
        verify(productRepository).existsById(1L);
        verify(productRepository).deleteById(1L);
    }

    @Test
    void deleteProduct_shouldReturnNotFound_whenProductDoesNotExist() {
        when(productRepository.existsById(1L)).thenReturn(false);

        ResponseEntity<String> response = productRestControler.deleteProduct(1L);

        assertEquals(404, response.getStatusCodeValue());
        assertTrue(response.getBody().contains("Produit non trouvé"));
        verify(productRepository).existsById(1L);
        verify(productRepository, never()).deleteById(any());
    }

    @Test
    void deleteProduct_shouldReturnServerError_whenExceptionOccurs() {
        when(productRepository.existsById(1L)).thenReturn(true);
        doThrow(new RuntimeException("Erreur")).when(productRepository).deleteById(1L);

        ResponseEntity<String> response = productRestControler.deleteProduct(1L);

        assertEquals(500, response.getStatusCodeValue());
        assertTrue(response.getBody().contains("Erreur"));
        verify(productRepository).existsById(1L);
        verify(productRepository).deleteById(1L);
    }
}