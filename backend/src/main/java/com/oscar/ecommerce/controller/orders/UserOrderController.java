package com.oscar.ecommerce.controller.orders;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.oscar.ecommerce.model.Order;
import com.oscar.ecommerce.repository.OrderRepository;
import com.oscar.ecommerce.util.ResponseUtil;

import cn.dev33.satoken.stp.StpUtil;

@RestController
@RequestMapping( "/api/orders/user" )
@CrossOrigin( origins = "http://localhost:5173" )
public class UserOrderController {
    
    private final OrderRepository orderRepository;

    public UserOrderController( OrderRepository orderRepository ) {

        this.orderRepository = orderRepository;

    }

    @GetMapping( "/getAll" )
    public ResponseEntity<?> getAll() {

        if( !StpUtil.isLogin() ) return ResponseUtil.badRequest("You are not logged in");

        Long userId = StpUtil.getLoginIdAsLong();

        List<Order> orders = orderRepository.findAllByUserId( userId );

        return ResponseUtil.succeed( Map.of( "orders", orders ) );

    }

}
