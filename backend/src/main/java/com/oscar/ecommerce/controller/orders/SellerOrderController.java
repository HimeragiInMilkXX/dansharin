package com.oscar.ecommerce.controller.orders;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.oscar.ecommerce.model.Order;
import com.oscar.ecommerce.model.Seller;
import com.oscar.ecommerce.repository.OrderRepository;
import com.oscar.ecommerce.repository.SellerRepository;
import com.oscar.ecommerce.util.ResponseUtil;

import cn.dev33.satoken.stp.StpUtil;

@RestController
@RequestMapping( "/api/orders/seller" )
@CrossOrigin( origins = "http://localhost:5173" )
public class SellerOrderController {
    
    private final OrderRepository orderRepository;
    private final SellerRepository sellerRepository;

    public SellerOrderController( OrderRepository orderRepository, SellerRepository sellerRepository ) {

        this.orderRepository = orderRepository;
        this.sellerRepository = sellerRepository;

    }

    @GetMapping( "/getAll" )
    public ResponseEntity<?> getAll() {

        if( !StpUtil.isLogin() ) return ResponseUtil.badRequest("You are not logged in");

        Long userId = StpUtil.getLoginIdAsLong();

        Seller seller = sellerRepository.findByUserId( userId ).orElse(null);

        if( seller == null ) return ResponseUtil.badRequest("You are not a seller");

        List<Order> orders = orderRepository.findAllBySellerId( seller.getId() );

        return ResponseUtil.succeed( Map.of( "orders", orders ) );

    }

    @PostMapping( "/setMessage/{orderId}" )
    public ResponseEntity<?> setMessage( @PathVariable Long orderId, @RequestBody Map<String, String> body ) {

        if( !StpUtil.isLogin() ) return ResponseUtil.badRequest("You are not logged in");

        Long userId = StpUtil.getLoginIdAsLong();

        Seller seller = sellerRepository.findByUserId( userId ).orElse(null);

        if( seller == null ) return ResponseUtil.badRequest("You are not a seller");

        Order order = orderRepository.findById( orderId ).orElse(null);

        if( order == null ) return ResponseUtil.badRequest("Order doesn't exist");

        String message = body.get("message");

        orderRepository.updateMessageFromSellerById(orderId, message);

        return ResponseUtil.succeed( Map.of( "message", "message updated!" ) );

    }

    @PostMapping( "/setDelivered/{orderId}" )
    public ResponseEntity<?> setDelivered( @PathVariable Long orderId, @RequestBody Map<String, Boolean> body ) {
        
        if( !StpUtil.isLogin() ) return ResponseUtil.badRequest("You are not logged in");

        Long userId = StpUtil.getLoginIdAsLong();

        Seller seller = sellerRepository.findByUserId( userId ).orElse(null);

        if( seller == null ) return ResponseUtil.badRequest("You are not a seller");

        Order order = orderRepository.findById( orderId ).orElse(null);

        if( order == null ) return ResponseUtil.badRequest("Order doesn't exist");

        boolean isDelivered = body.get( "isDelivered" );

        orderRepository.updateIsDeliveredById(orderId, isDelivered);

        return ResponseUtil.succeed( Map.of( "message", "status updated!" ) );

    }

    @PostMapping( "/setCompleted/{orderId}" )
    public ResponseEntity<?> setCompleted( @PathVariable Long orderId ) {


        if( !StpUtil.isLogin() ) return ResponseUtil.badRequest("You are not logged in");

        Long userId = StpUtil.getLoginIdAsLong();

        Seller seller = sellerRepository.findByUserId( userId ).orElse(null);

        if( seller == null ) return ResponseUtil.badRequest("You are not a seller");

        Order order = orderRepository.findById( orderId ).orElse(null);

        if( order == null ) return ResponseUtil.badRequest("Order doesn't exist");


        orderRepository.setIsCompletedById(orderId);

        return ResponseUtil.succeed( Map.of( "message", "order completed!" ) );

    }

}
