package com.oscar.ecommerce.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.hibernate.annotations.CreationTimestamp;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table( name = "users" )
@Data
public class User {
    
    @Id // This is primary key
    @GeneratedValue( strategy = GenerationType.IDENTITY ) // This is auto-increment
    private Long id;

    @Column( nullable = false, unique = true )
    private String email;

    @Column( nullable = false, unique = true )
    private String username;

    @Column( nullable = false )
    @JsonIgnore
    private String password;

    @JsonIgnore
    @OneToMany( mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true )
    private List<CartItem> cartItems = new ArrayList<>();

    @CreationTimestamp
    @Column( updatable = false )
    private LocalDateTime createdAt;

    public User() {}

    public User( String email, String username, String password ) {

        this.email = email;
        this.username = username;
        this.password = password;

    }
    
}
