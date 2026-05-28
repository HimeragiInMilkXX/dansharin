package com.oscar.ecommerce.dto.stock;

import com.oscar.ecommerce.types.Category;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class EditStockRequest {
    
    private String name;

    private Category category;

    private String description;

    private Double price;

}
