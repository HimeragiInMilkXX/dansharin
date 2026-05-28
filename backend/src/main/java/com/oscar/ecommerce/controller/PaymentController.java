package com.oscar.ecommerce.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.catalina.connector.Response;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.oscar.ecommerce.dto.payment.SellerOnboardingRequest;
import com.oscar.ecommerce.model.CartItem;
import com.oscar.ecommerce.model.Seller;
import com.oscar.ecommerce.model.User;
import com.oscar.ecommerce.repository.CartItemRepository;
import com.oscar.ecommerce.repository.SellerRepository;
import com.oscar.ecommerce.repository.StockRepository;
import com.oscar.ecommerce.repository.UserRepository;
import com.oscar.ecommerce.service.PaymentService;
import com.oscar.ecommerce.service.StripeConnectService;
import com.oscar.ecommerce.util.ResponseUtil;
import com.stripe.exception.StripeException;
import com.stripe.model.Account;
import com.stripe.model.AccountLink;
import com.stripe.model.PaymentIntent;

import cn.dev33.satoken.stp.StpUtil;

@RestController
@RequestMapping("/api/payments")
@CrossOrigin( origins = "http://localhost:5173" )
public class PaymentController {
    
    private final StripeConnectService stripeConnectService;
    private final PaymentService paymentService;
    private final SellerRepository sellerRepository;
    private final StockRepository stockRepository;
    private final UserRepository userRepository;
    private final CartItemRepository cartItemRepository;

    public PaymentController(
        StripeConnectService stripeConnectService,
        PaymentService paymentService,
        SellerRepository sellerRepository,
        StockRepository stockRepository,
        UserRepository userRepository,
        CartItemRepository cartItemRepository
    ) {
        this.stripeConnectService = stripeConnectService;
        this.paymentService = paymentService;
        this.sellerRepository = sellerRepository;
        this.stockRepository = stockRepository;
        this.userRepository = userRepository;
        this.cartItemRepository = cartItemRepository;
    }

    @PostMapping( "/sellers/onboard" )
    public ResponseEntity<?> startSellerOnboarding( @RequestBody SellerOnboardingRequest request ) {

        if( !StpUtil.isLogin() ) return ResponseUtil.error(401, "Not logged in" );

        User user = userRepository.findById( StpUtil.getLoginIdAsLong() ).orElse(null);

        if( user == null ) return ResponseUtil.error(404, "User not found!" );

        Seller seller = sellerRepository.findByUserId( user.getId() ).orElse(null);

        if( seller != null ) return ResponseUtil.badRequest( "You are already a seller!" );

        try {

            Account stripeAccount = stripeConnectService.createConnectedAccount( request.getEmail(), request.getCountry() );

            seller = new Seller( user, stripeAccount.getId(), false );
            sellerRepository.save( seller );

            AccountLink accountLink = stripeConnectService.createAccountLink(
                stripeAccount.getId(),
                "http://localhost:5173/seller/mypage",
                "http://localhost:5173/seller/onboard"
            );

            return ResponseUtil.succeed( Map.of(

                "accountId", stripeAccount.getId(),
                "onboardingUrl", accountLink.getUrl()

            ) );

        } catch( StripeException e ) {

            return ResponseUtil.badRequest( e.getMessage() );

        }

    }

    @GetMapping( "/sellers/status" )
    public ResponseEntity<?> checkSellerStatus() {

        try {

            Seller seller = sellerRepository.findByUserId( StpUtil.getLoginIdAsLong() ).orElse(null);

            if( seller == null ) return ResponseUtil.error(401, "Seller not found!" );

            boolean isReady = stripeConnectService.isAccountReady( seller.getStripeAccountId() );

            if( isReady && !seller.isOnBoardingComplete() ) {

                seller.setOnBoardingComplete( true );
                sellerRepository.save(seller);

            }

            return ResponseUtil.succeed( Map.of(

                "onboardingComplete", isReady,
                "canAcceptPayments", isReady

            ));

        } catch( StripeException e ) {

            return ResponseUtil.badRequest( e.getMessage() );

        }

    }

    @GetMapping( "/sellers/get/{userId}")
    public ResponseEntity<?> getSellerData( @PathVariable Long userId ) {

        User user = userRepository.findById( userId ).orElse(null);

        if( user == null ) return ResponseUtil.error(404, "User not found!" );

        Seller seller = sellerRepository.findByUserId( user.getId() ).orElse(null);

        if( seller == null ) return ResponseUtil.badRequest( "You are not a seller!" );

        return ResponseUtil.succeed( Map.of( "seller", seller ) ); 

    }

    @PostMapping("/checkout")
    public ResponseEntity<?> createMultiSellerCheckout() {

        if( !StpUtil.isLogin() ) return ResponseUtil.error(401, "Not logged in" );

        User user = userRepository.findById( StpUtil.getLoginIdAsLong() ).orElse(null);

        if( user == null ) return ResponseUtil.error(404, "User not found!" );

        List<CartItem> cartItems = user.getCartItems();

        Map<String, Long> sellerAmount = new HashMap<>();
        Long totalPriceInCents = 0L;

        for( CartItem cartItem : cartItems ) {

            Seller seller = sellerRepository.findByUserId( cartItem.getStock().getUser().getId() ).orElse(null);

            if( seller == null ) return ResponseUtil.error(404, "Seller of " + cartItem.getStock().getName() + " isn't found! Please contact us" );

            Long priceInCents = (Long) Math.round( cartItem.getStock().getPrice() * cartItem.getQuantity() * 100 );

            totalPriceInCents += priceInCents;

            sellerAmount.put( seller.getStripeAccountId(), priceInCents );

        }

        try {


            PaymentIntent paymentIntent = paymentService.createPlatformPaymentIntent( totalPriceInCents , "jpy", sellerAmount, StpUtil.getLoginIdAsLong() );
            
            return ResponseUtil.succeed( Map.of(
                "clientSecret", paymentIntent.getClientSecret(),
                "paymentIntentId", paymentIntent.getId()
            ) );

        } catch( StripeException e ) {

            return ResponseUtil.badRequest( e.getMessage() );

        }



    }

    @GetMapping("/dashboard/getLink")
    public ResponseEntity<?> getSellerDashboardLink() {

        if( !StpUtil.isLogin() ) return ResponseUtil.badRequest("You are not logged in");

        Long userId = StpUtil.getLoginIdAsLong();

        Seller seller = sellerRepository.findByUserId( userId ).orElse(null);

        if( seller == null ) return ResponseUtil.badRequest("You are not a seller");

        try {

            String loginUrl = paymentService.createSellerLoginLink( seller.getStripeAccountId() );
            return ResponseUtil.succeed( Map.of( "link", loginUrl ) );

        } catch( StripeException e ) {

            return ResponseUtil.error(500, "Eroor creating dashboard link");

        }

    }

}
