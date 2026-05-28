package com.oscar.ecommerce.service;

import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.stripe.exception.StripeException;
import com.stripe.model.LoginLink;
import com.stripe.model.PaymentIntent;
import com.stripe.model.Transfer;
import com.stripe.param.LoginLinkCreateParams;

@Service
public class PaymentService {
    
    private static final double PLATFORM_FEE_PERCENTAGE = 0.05;

    public PaymentIntent createPlatformPaymentIntent( Long totalAmountInCents, String currency, Map<String, Long> sellerAmount, Long userId ) throws StripeException {

        Long totalApplicationFee = Math.round( totalAmountInCents * PLATFORM_FEE_PERCENTAGE );

        Map<String, String> metadata = new HashMap<>();
        metadata.put( "platform_fee", totalApplicationFee.toString() );
        metadata.put( "user_id", userId.toString() );

        for( Map.Entry<String, Long> entry : sellerAmount.entrySet() )
            metadata.put( "seller_account_id_" + entry.getKey(), entry.getValue().toString() );

        return PaymentIntent.create( Map.of(

            "amount", totalAmountInCents,
            "currency", currency,
            "automatic_payment_methods", Map.of( "enabled", true ),
            "metadata", metadata

        ) );

    }

    public Transfer transferToSeller( Long amountToTransferInCents, String sellerStripeAccountId, String sourcePaymentIntentId ) throws StripeException {

        Map<String, Object> transfer = Map.of(

            "amount", amountToTransferInCents,
            "currency", "jpy",
            "destination", sellerStripeAccountId,
            "source_transaction", sourcePaymentIntentId

        );

        return Transfer.create( transfer );

    }

    public String createSellerLoginLink( String connectedAccountId ) throws StripeException {

        LoginLinkCreateParams params = LoginLinkCreateParams.builder().build();

        LoginLink loginLink = LoginLink.createOnAccount(connectedAccountId, params.toMap(), null);

        return loginLink.getUrl();

    }

}
