package com.oscar.ecommerce.dto.stock;

import com.oscar.ecommerce.types.Category;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class AddStockRequest {
    
    @NotBlank( message = "Name is required!" )
    private String name;

    private Category category;

    private String description;

    @Positive( message = "Invalid price!" )
    private double price;

}
