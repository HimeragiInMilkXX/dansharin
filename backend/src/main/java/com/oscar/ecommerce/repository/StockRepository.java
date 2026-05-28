package com.oscar.ecommerce.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.oscar.ecommerce.model.Stock;
import com.oscar.ecommerce.model.User;
import com.oscar.ecommerce.types.Category;

public interface StockRepository extends JpaRepository<Stock, Long>, JpaSpecificationExecutor<Stock> {
    
    List<Stock> findByPriceBetween( double min, double max );
    Optional<Stock> findByName( String name );
    boolean existsByName( String name );
    Page<Stock> findByCategory( Category category, Pageable pageable );
    Page<Stock> findByOrderByCreatedAtDesc( Pageable pageable );
    Page<Stock> findByUserOrderByCreatedAtDesc( User user, Pageable pageable );
    List<Stock> findAllByUserId( Long userId );

    void deleteById( Long stockId );

}
