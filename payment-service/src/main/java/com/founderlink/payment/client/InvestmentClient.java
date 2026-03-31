package com.founderlink.payment.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Feign Client for Investment Service
 */
@FeignClient(name = "INVESTMENT-SERVICE")
public interface InvestmentClient {

    @GetMapping("/investments/{id}")
    InvestmentResponse getInvestmentById(@PathVariable Long id);
}