package com.oscar.ecommerce.service;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.crossstore.ChangeSetPersister.NotFoundException;
import org.springframework.stereotype.Service;

import com.oscar.ecommerce.model.CartItem;
import com.oscar.ecommerce.model.Order;
import com.oscar.ecommerce.model.Seller;
import com.oscar.ecommerce.model.Stock;
import com.oscar.ecommerce.model.User;
import com.oscar.ecommerce.repository.OrderRepository;
import com.oscar.ecommerce.repository.SellerRepository;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private SellerRepository sellerRepository;

    public void placeOrder( CartItem cartItem ) throws Exception {

        User user = cartItem.getUser();
        Stock stock = cartItem.getStock();
        Seller seller = sellerRepository.findByUserId( stock.getUser().getId() ).orElse(null);

        if( user == null || seller == null ) throw new NotFoundException();

        Order order = new Order( user, seller, stock, cartItem.getQuantity() );

        orderRepository.save( order );

    }

}
