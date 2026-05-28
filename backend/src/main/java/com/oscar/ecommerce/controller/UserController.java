package com.oscar.ecommerce.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.oscar.ecommerce.model.Rating;
import com.oscar.ecommerce.model.Stock;
import com.oscar.ecommerce.model.User;
import com.oscar.ecommerce.repository.StockRepository;
import com.oscar.ecommerce.repository.UserRepository;
import com.oscar.ecommerce.service.CartItemService;
import com.oscar.ecommerce.service.RatingService;
import com.oscar.ecommerce.service.StockService;
import com.oscar.ecommerce.util.ResponseUtil;

import cn.dev33.satoken.stp.StpUtil;

@RestController
@RequestMapping( "/api/user" )
@CrossOrigin( origins = "http://localhost:5173" )
public class UserController {
    
    private final UserRepository userRepository;
    private final StockRepository stockRepository;
    private final CartItemService cartItemService;
    private final RatingService ratingService;
    private final StockService stockService;

    public UserController( UserRepository userRepository, StockRepository stockRepository, CartItemService cartItemService, RatingService ratingService, StockService stockService ) { 
        this.userRepository = userRepository;
        this.stockRepository = stockRepository;
        this.cartItemService = cartItemService;
        this.ratingService = ratingService;
        this.stockService = stockService;
    }

    @GetMapping( "/get/{id}" )
    public ResponseEntity<?> get( @PathVariable Long id ) {

        User user = userRepository.findById(id).orElse(null);

        if( user == null ) return ResponseUtil.error(404, "User not found!" );

        return ResponseUtil.succeed( Map.of( "user", user ) );

    }

    @GetMapping( "/cart/get" )
    public ResponseEntity<?> getCartByUserId() {

        if( !StpUtil.isLogin() ) return ResponseUtil.error( 401, "Not logged in" );

        User user = userRepository.findById(StpUtil.getLoginIdAsLong()).orElse(null);

        if( user == null ) return ResponseUtil.error( 404, "User not found" );

        return ResponseUtil.succeed( Map.of( "cartItems", cartItemService.getAllByUserId(user) ) );

    }

    @PostMapping( "/cart/update/{stockId}/{quantity}" )
    public ResponseEntity<?> updateCartItem( @PathVariable Long stockId, @PathVariable int quantity ) {

        if( !StpUtil.isLogin() ) return ResponseUtil.error( 401, "Not logged in" );

        Stock stock = stockRepository.findById(stockId).orElse(null);
        User user = userRepository.findById(StpUtil.getLoginIdAsLong()).orElse(null);

        if( stock == null ) return ResponseUtil.error( 404, "Stock not found" );
        if( user == null ) return ResponseUtil.error( 404, "User not found" );

        return ResponseUtil.succeed( Map.of( "cartItems", cartItemService.updateItemQuantity( user, stock, quantity ) ) );

    }

    @DeleteMapping( "/cart/delete/{stockId}" )
    public ResponseEntity<?> removeCartItem( @PathVariable Long stockId ) {

        if( !StpUtil.isLogin() ) return ResponseUtil.error( 401, "Not logged in" );

        Stock stock = stockRepository.findById(stockId).orElse(null);
        User user = userRepository.findById(StpUtil.getLoginIdAsLong()).orElse(null);

        try {

            return ResponseUtil.succeed( Map.of( "cartItems", cartItemService.removeItemFromCart(user, stock) ) );

        } catch( NullPointerException e ) {

            return ResponseUtil.badRequest( "CartItem not found!" );

        }
        
    }

    @GetMapping( "/rated/get/{userId}/{page}/{itemPerPage}" )
    public ResponseEntity<?> getUserRatedStocks( @PathVariable String userId, @PathVariable int page, @PathVariable int itemPerPage ) {

        User user = userRepository.findById( Long.parseLong(userId) ).orElse(null);

        if( user == null ) ResponseUtil.badRequest("User doesn't exist!");

        Map<String, ?> map = ratingService.getUserRatedStocks(user, itemPerPage, page - 1);

        Page<Rating> ratingPage = (Page<Rating>)map.get("page");

        Stock stocks[] = ((List<Stock>)map.get("stock")).toArray( new Stock[0] );
        List<Double> avgRatings = new ArrayList<>();

        if( stocks.length == 1 ) avgRatings.add( (Double) stockService.constructRatingObject( stocks ) );
        else avgRatings = (List<Double>) stockService.constructRatingObject( stocks );

        return ResponseUtil.succeed( Map.of(

            "stocks", Map.of(

                "totalPages", ratingPage.getTotalPages(),
                "totalStocks", ratingPage.getTotalElements(),
                "requestedStocks", map.get("stock")

            ),

            "avgRatings", avgRatings

        ) );

    }

}
