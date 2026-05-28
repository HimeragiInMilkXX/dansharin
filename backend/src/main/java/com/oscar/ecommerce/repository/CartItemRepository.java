package com.oscar.ecommerce.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.oscar.ecommerce.model.CartItem;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    
    List<CartItem> findAllByUserId( Long userId );
    void deleteByUserId( Long userId );
    Optional<CartItem> findByUserIdAndStockId( Long userId, Long stockId );

}
