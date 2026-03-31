package com.founderlink.investment.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Feign Client for Startup Service
 */
@FeignClient(name = "STARTUP-SERVICE")
public interface StartupClient {

    @GetMapping("/startups/{id}")
    StartupResponse getStartupById(@PathVariable Long id);
}