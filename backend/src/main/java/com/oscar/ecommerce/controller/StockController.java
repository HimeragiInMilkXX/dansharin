package com.oscar.ecommerce.controller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.apache.catalina.connector.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.oscar.ecommerce.dto.stock.AddStockRequest;
import com.oscar.ecommerce.dto.stock.EditStockRequest;
import com.oscar.ecommerce.dto.stock.StockFilterRequest;
import com.oscar.ecommerce.model.Rating;
import com.oscar.ecommerce.model.Seller;
import com.oscar.ecommerce.model.Stock;
import com.oscar.ecommerce.model.User;
import com.oscar.ecommerce.repository.RatingRepository;
import com.oscar.ecommerce.repository.SellerRepository;
import com.oscar.ecommerce.repository.StockRepository;
import com.oscar.ecommerce.repository.UserRepository;
import com.oscar.ecommerce.service.RatingService;
import com.oscar.ecommerce.service.StockService;
import com.oscar.ecommerce.service.StorageService;
import com.oscar.ecommerce.types.Category;
import com.oscar.ecommerce.util.ResponseUtil;
import com.oscar.ecommerce.util.records.StockRating;

import cn.dev33.satoken.stp.StpUtil;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/stock")
@CrossOrigin( origins = "http://localhost:5173" )
public class StockController {

    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private SellerRepository sellerRepository;

    @Autowired
    private StockRepository stockRepository;

    @Autowired
    private RatingRepository ratingRepository;

    private final StockService stockService;
    private final RatingService ratingService;

    public StockController( StockService stockService, RatingService ratingService ) { this.stockService = stockService; this.ratingService = ratingService; }

    @PostMapping( value = "/add", consumes = MediaType.MULTIPART_FORM_DATA_VALUE )
    public ResponseEntity<?> add( @Valid @RequestPart("data") AddStockRequest body, @RequestPart("files") List<MultipartFile> files ) {

        if( !StpUtil.isLogin() ) return ResponseUtil.error( 401, "Not logged in" );

        Seller seller = sellerRepository.findByUserId( StpUtil.getLoginIdAsLong() ).orElse(null);

        if( seller == null ) return ResponseUtil.error( 401, "Please create your connect account before adding a new product" );

        if( stockService.nameTaken(body.getName()) ) return ResponseUtil.badRequest("Item of the same name already exists");
        if( files.isEmpty() || files == null ) return ResponseUtil.badRequest( "Please at least upload one image!" );

        Long userId = StpUtil.getLoginIdAsLong();
        User user = userRepository.findById( userId ).orElseThrow( () -> new RuntimeException("User not found") );

        List<String> uploadImages;
        
        try {

            uploadImages = stockService.uploadStockImages( files );

        } catch( IOException e ) { return ResponseUtil.error( 409, "Images upload failed: " + e.getMessage() ); }

        return ResponseUtil.succeed( Map.of( "stock", stockService.addStock( body, user, uploadImages ) ) );

    }

    @PostMapping( value = "/edit/{stockId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE )
    public ResponseEntity<?> edit( @Valid @RequestPart("data") EditStockRequest body, @RequestPart( value = "files", required = false ) List<MultipartFile> files, @PathVariable Long stockId ) {
        
        if( !StpUtil.isLogin() ) return ResponseUtil.error( 401, "Not logged in" );

        Stock stock = stockRepository.findById( stockId ).orElse(null);

        if( stock == null ) return ResponseUtil.error(404, "Stock not found!" );

        Seller seller = sellerRepository.findByUserId( StpUtil.getLoginIdAsLong() ).orElse(null);

        if( seller == null ) return ResponseUtil.error( 401, "Please contact us!" );

        if( !seller.getUser().equals(stock.getUser()) ) return ResponseUtil.error( 401, "You are not owning this stock!" );

        List<String> uploadImages = new ArrayList<>();

        if( files != null && !files.isEmpty() ) {

            try {

                stockService.removeOldImages(stock);
                uploadImages = stockService.uploadStockImages( files );
                

            } catch( IOException e ) { return ResponseUtil.error( 409, "Images upload failed: " + e.getMessage() ); }

        }

        try {

            return ResponseUtil.succeed( Map.of( "stock", stockService.editStock( body, uploadImages, stock ) ) );

        } catch( Exception e ) { return ResponseUtil.error( 500, "Server Error: " + e.getMessage() ); }

    }

    @GetMapping("/get/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {

        Stock stock = stockService.getStockById(id);

        if( stockService.isStockNull(stock) ) return ResponseUtil.error(404, "Stock not found!" );

        Double avgRating = (Double) stockService.constructRatingObject( stock );

        return ResponseUtil.succeed( Map.of( "stock", stock, "avgRating", avgRating ) );

    }

    @GetMapping("/get/latest/{itemsToGet}")
    public ResponseEntity<?> getLatest(@PathVariable int itemsToGet) {

        List<Stock> stocks = stockService.getStockLatest(itemsToGet);

        if( stocks.isEmpty() ) return ResponseUtil.error(404, "No Items found");

        List<Double> avgRating = new ArrayList<>();

        if( stocks.size() == 1 ) avgRating.add( (Double) stockService.constructRatingObject( stocks.toArray( new Stock[0] ) ) );
        else avgRating = (List<Double>) stockService.constructRatingObject( stocks.toArray( new Stock[0] ) );

        return ResponseUtil.succeed( Map.of( "stocks", stocks, "avgRatings", avgRating ) );

    }

    @GetMapping("/get/{userId}/{pageNumber}/{itemsToGet}")
    public ResponseEntity<?> getByUser( @PathVariable Long userId, @PathVariable int pageNumber, @PathVariable int itemsToGet ) {

        User user = userRepository.findById(userId).orElse(null);

        if( user == null ) return ResponseUtil.error(404, "User not found");

        Map<String, Object> map = stockService.getStockOfUser(user, pageNumber - 1, itemsToGet);
        Stock stocks[] = ((List<Stock>) map.get("requestedStocks")).toArray( new Stock[0] );

        List<Double> avgRating = new ArrayList<>();

        if( stocks.length == 1 ) avgRating.add( (Double) stockService.constructRatingObject( stocks ) );
        else avgRating = (List<Double>) stockService.constructRatingObject( stocks );

        return ResponseUtil.succeed( Map.of( "stocks", map, "avgRatings", avgRating ) );

    }

    @GetMapping("/category/get/{category}/{pageNumber}/{itemsToGet}")
    public ResponseEntity<?> getByCategory( @PathVariable String category, @PathVariable int pageNumber, @PathVariable int itemsToGet ) {

        Category targetCategory = Category.valueOf( category == "miscellaneous" ? "MISC" : category.toUpperCase());

        Map<String, Object> map = stockService.getStockOfCategory(targetCategory, pageNumber - 1, itemsToGet);
        Stock stocks[] = ((List<Stock>) map.get("requestedStocks")).toArray( new Stock[0] );

        return ResponseUtil.succeed( Map.of( "stocks", map, "avgRatings", stockService.constructRatingObject(stocks) ) );
    }

    @PostMapping( "/search" )
    public ResponseEntity<?> search( @RequestBody StockFilterRequest filter ) {

        Page<Stock> page = stockService.search( filter );

        Stock stocks[] = page.getContent().toArray( new Stock[0] );
        List<Double> avgRatings = new ArrayList<>();

        if( stocks.length == 1 ) avgRatings.add( (Double) stockService.constructRatingObject( stocks ) );
        else avgRatings = (List<Double>) stockService.constructRatingObject( stocks );

        return ResponseUtil.succeed( Map.of(

            "totalPages", page.getTotalPages(),
            "availableStocks", page.getTotalElements(),
            "requestedStocks", page.getContent(),
            "avgRatings", avgRatings

        ) );

    }

    @GetMapping("/get/rating/{stockId}/{pageNumber}/{itemsToGet}")
    public ResponseEntity<?> getRatingByStockId( @PathVariable Long stockId, @PathVariable int pageNumber, @PathVariable int itemsToGet ) {

        if( stockService.getStockById(stockId) == null ) ResponseUtil.error(404, "Stock not found");

        Page<Rating> ratings = ratingService.getRatingsByStockId(pageNumber - 1, itemsToGet, stockId);

        return ResponseUtil.succeed( Map.of(

            "totalPages", ratings.getTotalPages(),
            "availableRatings", ratings.getTotalElements(),
            "requestedRatings", ratings.getContent()

        ));

    }

    @PostMapping("/add/rating/{stockId}")
    public ResponseEntity<?> addRating( @RequestBody Map<String, Object> body, @PathVariable Long stockId ) {

        if( !StpUtil.isLogin() ) return ResponseUtil.error( 401, "Not logged in" );

        User user = userRepository.findById( StpUtil.getLoginIdAsLong() ).orElse(null);

        if( user == null ) return ResponseUtil.error( 404, "User not found" );

        int rating = (int) body.get("rating");
        if( rating > 5 ) rating = 5;

        String comment = (String) body.get("comment");

        Stock stock = stockService.getStockById(stockId);

        Rating newRating = ratingService.makeRating(user, stock, rating, comment);

        return ResponseUtil.succeed( Map.of( "rating", newRating ) );

    }

    @PostMapping("/remove/{stockId}")
    public ResponseEntity<?> removeStock( @PathVariable Long stockId ) {

        if( !StpUtil.isLogin() ) return ResponseUtil.error( 401, "Not logged in" );
        
        if( !stockService.stockExist(stockId) ) return ResponseUtil.error( 500, "Stock not found" );

        User user = userRepository.findById(StpUtil.getLoginIdAsLong()).orElse(null);

        if( user == null ) return ResponseUtil.error( 500, "User not found" );

        try {

            stockService.removeStock(user.getId(), stockId);

        } catch( Exception e ) {

            return ResponseUtil.error(500, e.getMessage());

        }

        return ResponseUtil.succeed( Map.of( "message", "stock deleted" ) );

    }

    @GetMapping("/get/toprated/{pageNumber}/{itemsToGet}")
    public ResponseEntity<?> getTopRated( @PathVariable int pageNumber, @PathVariable int itemsToGet ) {

        Page<StockRating> stocks = ratingRepository.findTopRatedStock(PageRequest.of(pageNumber - 1, itemsToGet));

        List<Double> avgRatings = new ArrayList<>();
        List<Stock> stocksItem = new ArrayList<>();

        for( StockRating stockRating : stocks ) {
            avgRatings.add( stockRating.avgRating() );
            stocksItem.add( stockRating.stock() );
        }

        return ResponseUtil.succeed( Map.of(

            "stocks", Map.of(

                "totalPages", stocks.getTotalPages(),
                "totalStocks", stocks.getTotalElements(),
                "requestedStocks", stocksItem

            ),

            "avgRatings", avgRatings

        ) );

    }

}
