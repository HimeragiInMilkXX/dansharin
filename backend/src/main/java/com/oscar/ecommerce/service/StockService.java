package com.oscar.ecommerce.service;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.oscar.ecommerce.dto.stock.AddStockRequest;
import com.oscar.ecommerce.dto.stock.EditStockRequest;
import com.oscar.ecommerce.dto.stock.StockFilterRequest;
import com.oscar.ecommerce.model.Rating;
import com.oscar.ecommerce.model.Stock;
import com.oscar.ecommerce.model.User;
import com.oscar.ecommerce.repository.StockRepository;
import com.oscar.ecommerce.spec.StockSpecifications;
import com.oscar.ecommerce.types.Category;

@Service
public class StockService {
    
    @Autowired
    private StockRepository stockRepository;

    @Autowired
    private StorageService storageService;

    @Autowired
    private RatingService ratingService;

    public boolean nameTaken( String name ) { return stockRepository.existsByName(name); }
    public boolean isStockNull( Stock stock ) { return stock == null; }

    public Object constructRatingObject( Stock ...stocks ) {

        if( stocks.length == 1 ) return ratingService.getAvgRatingByStockId(stocks[0]);

        List<Double> avgRatings = new ArrayList<Double>();
        
        for( Stock stock : stocks )
            avgRatings.add(ratingService.getAvgRatingByStockId( stock ) );

        return avgRatings;

    }

    public Stock addStock( AddStockRequest req, User user, List<String> images ) {
        
        Stock stock = new Stock(

            req.getName(),
            req.getCategory() == null ? Category.MISC : req.getCategory(),
            user,
            images,
            req.getDescription() == null ? "" : req.getDescription(),
            req.getPrice()

        );

        return stockRepository.save(stock);

    }

    public Stock editStock( EditStockRequest req, List<String> images, Stock stock ) throws Exception {

        String name = req.getName();
        Category category = req.getCategory();
        String description = req.getDescription();
        Double price = req.getPrice();

        if( name != null && !name.isBlank() && !name.isEmpty() ) stock.setName(name);
        
        if( category != null ) stock.setCategory(category);

        if( category != null && !description.isBlank() && !description.isEmpty() ) stock.setDescription(description);

        if( price != null && price >= 1 ) stock.setPrice( price );

        if( !images.isEmpty() ) stock.setImages(images);

        return stockRepository.save(stock);

    }

    public Stock getStockById( Long id ) {

        Stock stock = stockRepository.findById(id).orElse(null);
        return stock;

    }

    public List<Stock> getStockLatest( int itemsToGet ) {

        Page<Stock> stocks = stockRepository.findByOrderByCreatedAtDesc( PageRequest.of( 0, itemsToGet ) );
        
        return stocks.getContent();

    }

    public Map<String, Object> getStockOfUser( User user, int pageNumber, int itemsToGet ) {

        Page<Stock> stocks = stockRepository.findByUserOrderByCreatedAtDesc(user, PageRequest.of( pageNumber, itemsToGet ) );
        return Map.of(
            "totalPages", stocks.getTotalPages(),
            "totalStocks", stocks.getTotalElements(),
            "requestedStocks", stocks.getContent()
        );

    }

    public Map<String, Object> getStockOfCategory( Category category, int pageNumber, int itemsToGet ) {

        Page<Stock> stocks = stockRepository.findByCategory(category, PageRequest.of( pageNumber, itemsToGet ) );
        return Map.of(
            "totalPages", stocks.getTotalPages(),
            "totalStocks", stocks.getTotalElements(),
            "requestedStocks", stocks.getContent()
        );

    }

    public Page<Stock> search( StockFilterRequest f ) {

        LocalDateTime from = null;
        LocalDateTime to = null;

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        if( f.getCreatedFrom() != null && !f.getCreatedFrom().isBlank() )
            from = LocalDate.parse( f.getCreatedFrom(), fmt ).atStartOfDay();

        if( f.getCreatedTo() != null && !f.getCreatedTo().isBlank() )
            to = LocalDate.parse( f.getCreatedTo(), fmt ).atTime(23, 59, 59);

        Specification<Stock> spec = StockSpecifications.withFilters(
            f.getCategory(),
            f.getMinPrice(),
            f.getMaxPrice(),
            f.getSearchString(),
            from,
            to
        );

        String sortBy = ( f.getSortBy() == null || f.getSortBy().isBlank() ) ? "createdAt" : f.getSortBy();
        if( !Arrays.asList("price", "createdAt", "name").contains( f.getSortBy() ) ) sortBy = "createdAt";

        Sort.Direction dir = "asc".equalsIgnoreCase(f.getSortDir()) ? Sort.Direction.ASC : Sort.Direction.DESC;

        Sort sort = Sort.by( dir, sortBy );

        int page = f.getPage() != null ? f.getPage() - 1 : 0;
        int size = f.getSize() != null ? f.getSize() : 10;

        Pageable pageable = PageRequest.of( page, size, sort );

        return stockRepository.findAll( spec, pageable );

    }

    public List<String> uploadStockImages( List<MultipartFile> files ) throws IOException {

        List<String> filenames = new ArrayList<String>();
        
        for( MultipartFile file : files) {

            String storedName = storageService.store( file, "stocks" );
            String url = "http://localhost:8080/uploads/" + storedName;
            filenames.add( url );

        }

        return filenames;

    }

    public void removeOldImages( Stock stock ) throws IOException {

        for( String imgPath: stock.getImages() ) {

            String path = imgPath.split("http://localhost:8080/")[1];

            storageService.delete( path, "stocks" );

        }

        stock.getImages().clear();

        stockRepository.save(stock);

    }

    public void updateStock(  ) {
        
    }

    public void removeStock( Long userId, Long stockId ) throws Exception {

        stockRepository.deleteById( stockId );

    }

    public boolean stockExist( Long stockId ) {

        return stockRepository.existsById(stockId);

    }

}
