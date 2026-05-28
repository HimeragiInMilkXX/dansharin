package com.oscar.ecommerce.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.oscar.ecommerce.model.Seller;

public interface SellerRepository extends JpaRepository<Seller, Long> {
    
    Optional<Seller> findByUserId( Long userId );

}
