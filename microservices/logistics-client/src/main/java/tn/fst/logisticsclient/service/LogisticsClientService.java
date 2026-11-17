package tn.fst.logisticsclient.service;

import io.github.resilience4j.retry.annotation.Retry;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;

import org.springframework.stereotype.Service;

import tn.fst.logisticsclient.clients.LogisticsFeignClient;
import tn.fst.logisticsclient.dto.LogisticsDTO;

@Service
public class LogisticsClientService {

    private final LogisticsFeignClient logisticsFeignClient;

    public LogisticsClientService(LogisticsFeignClient logisticsFeignClient) {
        this.logisticsFeignClient = logisticsFeignClient;
    }

    @Retry(name = "logisticsService", fallbackMethod = "fallback")
    @RateLimiter(name = "logisticsService", fallbackMethod = "fallback")
    @CircuitBreaker(name = "logisticsService", fallbackMethod = "fallback")
    public LogisticsDTO getById(Integer id) {
        return logisticsFeignClient.getById(id);
    }

    public LogisticsDTO fallback(Integer id, Throwable ex) {
        System.err.println("Resilience4j Fallback : " + ex.getMessage());
        return null;
    }
}
