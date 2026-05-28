package com.oscar.ecommerce.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.oscar.ecommerce.model.Rating;
import com.oscar.ecommerce.model.Stock;
import com.oscar.ecommerce.model.User;
import com.oscar.ecommerce.repository.RatingRepository;

@Service
public class RatingService {
    
    @Autowired
    private RatingRepository ratingRepository;
    
    public Page<Rating> getRatingsByStockId( int page, int itemsToGet, Long id ) {

        Page<Rating> pageable = ratingRepository.findByStockId( id, PageRequest.of( page, itemsToGet, Sort.by(Sort.Direction.DESC, "createdAt") ) );

        return pageable;

    }

    public Rating makeRating( User user, Stock stock, int rating, String comment ) {

        Rating newRating = new Rating(stock, user, rating, comment);
        return ratingRepository.save( newRating );

    }

    public Double getAvgRatingByStockId( Stock stock ) {

        Double rating = ratingRepository.findAverageRatingByStockId( stock.getId() );
        if( rating == null ) return 0D;

        return ratingRepository.findAverageRatingByStockId( stock.getId() );

    }

    public Map<String, ?> getUserRatedStocks( User user, int size, int page ) {

        Long userId = user.getId();

        Pageable pageable = PageRequest.of( page, size );

        Page<Rating> ratings = ratingRepository.findAllByUserId( userId, pageable );
        List<Stock> ratedStocks = new ArrayList<Stock>();

        for( Rating rating : ratings.getContent() )
            ratedStocks.add( rating.getStock() );

        return Map.of(

            "page", ratings,
            "stock", ratedStocks

        );

    }

}
