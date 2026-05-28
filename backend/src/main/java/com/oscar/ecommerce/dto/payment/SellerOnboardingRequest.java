package com.oscar.ecommerce.dto.payment;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class SellerOnboardingRequest {
    
    @NotBlank( message = "Please provide a email address" )
    private String email;

    @NotBlank( message = "Please provide your country" )
    private String country;

}
