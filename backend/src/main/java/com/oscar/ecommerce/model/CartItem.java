package com.oscar.ecommerce.model;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Data;

@Entity
@Table( name = "cartItem", uniqueConstraints = { @UniqueConstraint( columnNames = { "user_id", "stock_id" } ) } )
@Data
public class CartItem {
    
    @Id
    @GeneratedValue( strategy = GenerationType.IDENTITY )
    private Long id;

    @JsonIgnore
    @ManyToOne( fetch = FetchType.LAZY )
    @JoinColumn( name = "user_id", nullable = false )
    private User user;

    @ManyToOne( fetch = FetchType.LAZY )
    @JoinColumn( name = "stock_id", nullable = false )
    private Stock stock;

    @Column( nullable = false )
    private int quantity;

    public CartItem() {}

    public CartItem( User user, Stock stock, int quantity ) {

        this.user = user;
        this.stock = stock;
        this.quantity = quantity;

    }

}
