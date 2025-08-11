package com.alten.demo.repository;

import com.alten.demo.entities.WishlistItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WishlistItemRepository extends JpaRepository<WishlistItem, Long> {
    List<WishlistItem> findByCustomerEmail(String email);
    void deleteByCustomerEmailAndProductId(String email, Long productId);
}