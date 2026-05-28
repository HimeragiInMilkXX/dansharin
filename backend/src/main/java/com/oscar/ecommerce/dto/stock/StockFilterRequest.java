package com.oscar.ecommerce.dto.stock;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class StockFilterRequest {
    
    private String category;
    private Double minPrice;
    private Double maxPrice;

    private String searchString;

    private String createdFrom;
    private String createdTo;

    private String sortBy;
    private String sortDir;

    private Integer page;
    private Integer size;

}
