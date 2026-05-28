package com.oscar.ecommerce.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.crossstore.ChangeSetPersister.NotFoundException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.HttpClientErrorException.NotFound;

import com.oscar.ecommerce.model.CartItem;
import com.oscar.ecommerce.repository.CartItemRepository;
import com.oscar.ecommerce.repository.UserRepository;
import com.oscar.ecommerce.service.CartItemService;
import com.oscar.ecommerce.service.OrderService;
import com.oscar.ecommerce.service.PaymentService;
import com.oscar.ecommerce.util.ResponseUtil;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.exception.StripeException;
import com.stripe.model.Event;
import com.stripe.model.PaymentIntent;
import com.stripe.net.Webhook;

import cn.dev33.satoken.stp.StpUtil;

@RestController
@CrossOrigin( origins = "http://localhost:5173" )
@RequestMapping( "/api/stripe/webhook" )
public class StripeWebhookController {
    
    private final PaymentService paymentService;
    private final CartItemService cartItemService;
    private final OrderService orderService;

    private final CartItemRepository cartItemRepository;

    @Value("${stripe.webhook.secret.test}")
    private String webhookSecret;

    private static final double PLATFORM_PEE_PERCENTAGE = 0.05;

    public StripeWebhookController( PaymentService paymentService, CartItemService cartItemService, CartItemRepository cartItemRepository, OrderService orderService ) {
        this.paymentService = paymentService;
        this.cartItemService = cartItemService;
        this.cartItemRepository = cartItemRepository;
        this.orderService = orderService;
    }

    @PostMapping
    public ResponseEntity<String> handleStripeEvent( @RequestBody String payload, @RequestHeader("Stripe-Signature") String sigHeader ) {

        Event event;

        try { event = Webhook.constructEvent( payload, sigHeader, webhookSecret ); }
        catch( SignatureVerificationException e ) { return ResponseEntity.badRequest().body("Invalid signature!"); }

        if( "payment_intent.succeeded".equals( event.getType() ) ) {

            PaymentIntent paymentIntent = ( PaymentIntent ) event.getData().getObject();
            if( paymentIntent == null ) return ResponseEntity.ok( "Event received" );
            
            try {

                distributeFunds(paymentIntent);

                Long userId = Long.parseLong(paymentIntent.getMetadata().get("user_id"));

                List<CartItem> cartItems = cartItemRepository.findAllByUserId(userId);

                for( CartItem cartItem : cartItems ) {

                    try {

                        orderService.placeOrder(cartItem);

                    } catch( Exception e ) {

                        e.printStackTrace();

                    }

                }

                cartItemService.clearCart( userId );

            } catch( StripeException e ) {

                System.out.println( e.getMessage());
                return ResponseEntity.status(500).body(e.getMessage());

            }

        }
    

        return ResponseEntity.ok( "Event processed successfully." );

    }

    private void distributeFunds( PaymentIntent paymentIntent ) throws StripeException {

        Map<String, String> metadata = paymentIntent.getMetadata();
        String chargeId = paymentIntent.getLatestCharge(); // This is it!

        for( Map.Entry<String, String> entry : metadata.entrySet() ) {

            System.out.println( entry.toString() );
            
            if( entry.getKey().startsWith("seller_account_id_") ) {
                String stripeAccountId = entry.getKey().substring("seller_account_id_".length());
                Long sellerGrossAmount = Long.parseLong( entry.getValue() );

                long sellerFeeShare = Math.round( sellerGrossAmount * PLATFORM_PEE_PERCENTAGE );
                Long amountToTransfer = sellerGrossAmount - sellerFeeShare;

                paymentService.transferToSeller(amountToTransfer, stripeAccountId, chargeId);

            }

        }

    }

}
