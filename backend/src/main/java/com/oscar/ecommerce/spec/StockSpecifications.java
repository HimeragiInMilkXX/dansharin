package com.oscar.ecommerce.spec;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;

import com.oscar.ecommerce.model.Stock;
import com.oscar.ecommerce.types.Category;

import jakarta.persistence.criteria.Predicate;

public class StockSpecifications {
    
    public static Specification<Stock> withFilters(

        String category,
        Double minPrice,
        Double maxPrice,
        String searchString,
        LocalDateTime createdFrom,
        LocalDateTime createdTo

    ) {

        return ( root, query, cb ) -> {

            List<Predicate> predicates = new ArrayList<>();

            if( category != null && !category.isBlank() )
                predicates.add( cb.equal( root.get("category"), Category.valueOf( category.toLowerCase().equals("miscellaneous") ? "MISC" : category.toUpperCase())) );

            if( searchString != null && !searchString.isBlank() ) {

                String like = "%" + searchString.toLowerCase() + "%";

                predicates.add(

                    cb.or(

                        cb.like( cb.lower(root.get("name")), like),
                        cb.like( cb.lower(root.get("description")), like)

                    )

                );

            }

            if( minPrice != null )
                predicates.add( cb.greaterThanOrEqualTo(root.get("price"), minPrice) );

            if( maxPrice != null )
                predicates.add( cb.lessThanOrEqualTo( root.get("price"), maxPrice ) );

            if( createdFrom != null )
                predicates.add( cb.greaterThanOrEqualTo(root.get("createdAt"), createdFrom) );

            if( createdTo != null )
                predicates.add( cb.lessThanOrEqualTo( root.get("createdAt"), createdTo ) );

            return cb.and( predicates.toArray( new Predicate[0] ) );

        };

    }

}
