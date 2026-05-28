package com.oscar.ecommerce.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.oscar.ecommerce.model.CartItem;
import com.oscar.ecommerce.model.Stock;
import com.oscar.ecommerce.model.User;
import com.oscar.ecommerce.repository.CartItemRepository;

@Service
public class CartItemService {
    
    @Autowired
    private CartItemRepository cartItemRepository;

    public List<CartItem> getAllByUserId( User user ) {

        return cartItemRepository.findAllByUserId( user.getId() );

    }

    public List<CartItem> updateItemQuantity( User user, Stock stock, int quantity ) {

        CartItem cartItem = cartItemRepository.findByUserIdAndStockId( user.getId(), stock.getId() ).orElse(null);

        if( cartItem == null )
            cartItem = new CartItem( user, stock, 1 );
        else
            cartItem.setQuantity(quantity);

        cartItemRepository.save( cartItem );

        return cartItemRepository.findAllByUserId( user.getId() );

    }

    public List<CartItem> removeItemFromCart( User user, Stock stock ) throws NullPointerException {

        CartItem cartItem = cartItemRepository.findByUserIdAndStockId( user.getId(), stock.getId() ).orElse(null);

        if( cartItem == null ) throw new NullPointerException();

        cartItemRepository.delete(cartItem);

        return cartItemRepository.findAllByUserId( user.getId() );
            

    }

    @Transactional
    public void clearCart( Long userId ) {
        
        cartItemRepository.deleteByUserId( userId );

    }

}
