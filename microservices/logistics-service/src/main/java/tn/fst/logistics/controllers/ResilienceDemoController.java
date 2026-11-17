package tn.fst.logistics.controllers;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.RequestNotPermitted;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ResilienceDemoController {

    @GetMapping("/resilience/demo")
    @Retry(name = "logisticsService", fallbackMethod = "fallback")
    @CircuitBreaker(name = "logisticsService")
    @RateLimiter(name = "logisticsService", fallbackMethod = "rateLimitFallback")
    public String demo(@RequestParam(defaultValue = "false") boolean fail) {
        if (fail) {
            throw new RuntimeException("Echec simule");
        }
        return "OK";
    }

    public String rateLimitFallback(boolean fail, RequestNotPermitted e) {
        return "Rate limit : trop de requetes";
    }

    public String fallback(boolean fail, Throwable t) {
        return "Fallback : service temporairement indisponible";
    }
}