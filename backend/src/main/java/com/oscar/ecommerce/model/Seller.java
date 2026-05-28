package com.oscar.ecommerce.model;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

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
@Table( name = "sellers", uniqueConstraints = { @UniqueConstraint( columnNames = { "user_id" } ) } )
@Data
public class Seller {
    
    @Id
    @GeneratedValue( strategy = GenerationType.IDENTITY )
    private Long id;

    @ManyToOne( fetch = FetchType.LAZY )
    @JoinColumn( name = "user_id", nullable = false )
    private User user;

    private String stripeAccountId;

    @Column( nullable = false )
    private boolean onBoardingComplete = false;

    @CreationTimestamp
    @Column( updatable = false )
    private LocalDateTime createdAt;

    public Seller() {}

    public Seller( User user, String stripeAccountId, boolean onBoardingComplete ) {

        this.user = user;
        this.stripeAccountId = stripeAccountId;
        this.onBoardingComplete = onBoardingComplete;

    }

}
