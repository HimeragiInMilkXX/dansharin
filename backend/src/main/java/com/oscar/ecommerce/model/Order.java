package com.oscar.ecommerce.model;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import lombok.Data;

@Entity
@Table( name = "orders" )
@Data
public class Order {
    
    @Id
    @GeneratedValue( strategy = GenerationType.IDENTITY )
    private Long id;

    @ManyToOne( fetch = FetchType.LAZY )
    @JoinColumn( name = "user_id", nullable = false )
    private User user;

    @ManyToOne( fetch = FetchType.LAZY )
    @JoinColumn( name = "seller_id", nullable = false )
    private Seller seller;

    @ManyToOne( fetch = FetchType.LAZY )
    @JoinColumn( name = "stock_id", nullable = false )
    private Stock stock;

    @Column( nullable = false )
    private Integer quantity;

    @Column( nullable = false )
    private boolean isDelivered;

    @Column( nullable = false )
    private boolean isCompleted;

    @Column( nullable = true )
    private String messageFromSeller;

    @CreationTimestamp
    @Column( updatable = false )
    private String orderedAt;

    @UpdateTimestamp
    @Column( updatable = true )
    private String lastUpdateAt;

    public Order() {}

    public Order( User user, Seller seller, Stock stock, Integer quantity ) {

        this.user = user;
        this.seller = seller;
        this.stock = stock;
        this.quantity = quantity;

        this.isDelivered = false;
        this.isCompleted = false;
        this.messageFromSeller = "";

    }

}
