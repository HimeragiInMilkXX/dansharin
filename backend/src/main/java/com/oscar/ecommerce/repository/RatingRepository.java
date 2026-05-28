package com.oscar.ecommerce.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.oscar.ecommerce.model.Rating;
import com.oscar.ecommerce.util.records.StockRating;


public interface RatingRepository extends JpaRepository<Rating, Long>, JpaSpecificationExecutor<Rating> {
    
    Page<Rating> findByStockId( Long id, Pageable pageable );

    @Query("SELECT AVG(r.rating) FROM Rating r WHERE r.stock.id = :stockId" )
    Double findAverageRatingByStockId( @Param( "stockId" ) Long stockId );

    Page<Rating> findAllByUserId( Long id, Pageable pageable );

    @Query("SELECT new com.oscar.ecommerce.util.records.StockRating(r.stock, AVG(r.rating)) FROM Rating r GROUP BY r.stock ORDER BY AVG(r.rating) DESC")
    Page<StockRating> findTopRatedStock(Pageable pageable);

}
