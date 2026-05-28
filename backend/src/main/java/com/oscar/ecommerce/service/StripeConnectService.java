package com.oscar.ecommerce.service;

import java.util.Map;

import org.springframework.stereotype.Service;

import com.stripe.exception.StripeException;
import com.stripe.model.Account;
import com.stripe.model.AccountLink;

@Service
public class StripeConnectService {
    
    public Account createConnectedAccount( String email, String country ) throws StripeException {

        return Account.create( Map.of(

            "type", "express",
            "email", email,
            "country", country,
            "capabilities", Map.of(
                "card_payments", Map.of( "requested", true ),
                "transfers", Map.of( "requested", true )
            )

        ) );

    }

    public AccountLink createAccountLink( String stripeAccountId, String returnUrl, String refreshUrl ) throws StripeException {

        return AccountLink.create( Map.of(

            "account", stripeAccountId,
            "refresh_url", refreshUrl,
            "return_url", returnUrl,
            "type", "account_onboarding"

        ) );

    }

    public boolean isAccountReady( String stripeAccountId ) throws StripeException {

        Account account = Account.retrieve( stripeAccountId );

        return account.getChargesEnabled() && account.getPayoutsEnabled();

    }

    public Account getAccount( String stripeAcccuntId ) throws StripeException {

        return Account.retrieve( stripeAcccuntId );

    }

}
