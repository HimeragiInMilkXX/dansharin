package com.oscar.ecommerce.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.oscar.ecommerce.model.Order;

import jakarta.transaction.Transactional;

public interface OrderRepository extends JpaRepository<Order, Long> {
    
    List<Order> findAllByUserId( Long userId );
    List<Order> findAllBySellerId( Long sellerId );

    @Modifying
    @Transactional
    @Query( "UPDATE Order o SET o.messageFromSeller = :message WHERE o.id = :orderId" )
    int updateMessageFromSellerById( @Param( "orderId") Long orderId, @Param( "message" ) String message );

    @Modifying
    @Transactional
    @Query( "UPDATE Order o SET o.isDelivered = :isDelivered WHERE o.id = :orderId" )
    int updateIsDeliveredById( @Param( "orderId" ) Long orderId, @Param( "isDelivered" ) boolean isDelivered );

    @Modifying
    @Transactional
    @Query( "UPDATE Order o SET o.isCompleted = true WHERE o.id = :orderId" )
    int setIsCompletedById( @Param( "orderId" ) Long orderId );

}
