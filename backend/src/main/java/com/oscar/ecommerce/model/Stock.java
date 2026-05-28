package com.oscar.ecommerce.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.oscar.ecommerce.types.Category;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table( name = "stocks" )
@Data
public class Stock {
    
    @Id
    @GeneratedValue( strategy = GenerationType.IDENTITY )
    private Long id;

    @Column( nullable = false, unique = true )
    private String name;

    @Enumerated( EnumType.STRING )
    @Column( nullable = false )
    private Category category;

    @ManyToOne( fetch = FetchType.LAZY )
    @JoinColumn( name = "user_id", nullable = false )
    private User user;

    @ElementCollection
    @CollectionTable( name = "stock_images", joinColumns = @JoinColumn( name = "stock_id" ) )
    @Column( name = "image" )
    private List<String> images = new ArrayList<>();

    @Column( nullable = false )
    private String description;

    @Column( nullable = false )
    private double price;

    @JsonIgnore
    @OneToMany(mappedBy = "stock", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Rating> ratings = new ArrayList<>();

    @CreationTimestamp
    @Column( updatable = false )
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public Stock() {}

    public Stock( String name, Category category, User user, List<String> images, String description, double price ) {

        this.name = name;
        this.category = category;
        this.user = user;
        this.images = images;
        this.description = description;
        this.price = price;

    }

}
