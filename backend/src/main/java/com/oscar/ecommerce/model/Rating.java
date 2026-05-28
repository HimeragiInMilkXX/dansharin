package com.oscar.ecommerce.model;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table( name = "ratings", uniqueConstraints = { @UniqueConstraint( columnNames = { "stock_id", "user_id" } ) } )
@Data
public class Rating {
    
    @Id
    @GeneratedValue( strategy = GenerationType.IDENTITY )
    private Long id;

    @JsonIgnore
    @ManyToOne( fetch = FetchType.LAZY )
    @JoinColumn( name = "stock_id", nullable = false )
    private Stock stock;

    @ManyToOne( fetch = FetchType.LAZY )
    @JoinColumn( name = "user_id", nullable = false )
    private User user;

    @Column( nullable = false )
    private int rating;

    @Column( columnDefinition = "TEXT" )
    private String comment;

    @CreationTimestamp
    @Column( updatable = false, nullable = false )
    private LocalDateTime createdAt;

    public Rating() {}

    public Rating(Stock stock, User user, int rating, String comment) {
        this.stock = stock;
        this.user = user;
        this.rating = rating;
        this.comment = comment;
    }

}
