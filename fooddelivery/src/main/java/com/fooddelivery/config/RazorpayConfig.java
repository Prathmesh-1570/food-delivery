package com.fooddelivery.config;

import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RazorpayConfig {

    @Bean
    public RazorpayClient razorpayClient(AppProperties properties) throws RazorpayException {
        return new RazorpayClient(
                properties.getRazorpay().getKey(),
                properties.getRazorpay().getSecret()
        );
    }
}
