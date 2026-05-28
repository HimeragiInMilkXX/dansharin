package com.oscar.ecommerce.util.records;

import com.oscar.ecommerce.model.Stock;

public record StockRating( Stock stock, Double avgRating ) {

    public StockRating( Stock stock, Double avgRating ) {

        this.avgRating = avgRating;
        this.stock = stock;

    }

}
