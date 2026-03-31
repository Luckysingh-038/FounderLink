//
//package com.founderlink.investment.service;
//
//import com.founderlink.investment.dto.InvestmentRequest;
//import com.founderlink.investment.dto.InvestmentResponse;
//import com.founderlink.investment.entity.Investment;
//import com.founderlink.investment.event.EventPublisher;
//import com.founderlink.investment.exception.InvalidInputException;
//import com.founderlink.investment.exception.ResourceNotFoundException;
//import com.founderlink.investment.repository.InvestmentRepository;
//import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.cache.annotation.CacheEvict;
//import org.springframework.cache.annotation.Cacheable;
//import org.springframework.stereotype.Service;
//
//import java.util.ArrayList;
//import java.util.List;
//import java.util.stream.Collectors;
//
//@Service
//public class InvestmentService {
//
//    private static final Logger logger =
//        LoggerFactory.getLogger(InvestmentService.class);
//
//    @Autowired
//    private InvestmentRepository investmentRepository;
//
//    @Autowired
//    private EventPublisher eventPublisher;
//
//    // Create investment — evict cache
//    @CacheEvict(value = {"investments", "investmentsByStartup",
//        "investmentsByInvestor"}, allEntries = true)
//    @CircuitBreaker(name = "investmentService",
//        fallbackMethod = "createInvestmentFallback")
//    public InvestmentResponse createInvestment(
//            InvestmentRequest request) {
//        logger.info("Creating investment for startupId: {}",
//            request.getStartupId());
//
//        if (request.getStartupId() == null) {
//            throw new InvalidInputException(
//                "Startup ID cannot be null!");
//        }
//        if (request.getInvestorId() == null) {
//            throw new InvalidInputException(
//                "Investor ID cannot be null!");
//        }
//        if (request.getAmount() == null || request.getAmount() <= 0) {
//            throw new InvalidInputException(
//                "Investment amount must be greater than 0!");
//        }
//
//        Investment investment = new Investment();
//        investment.setStartupId(request.getStartupId());
//        investment.setInvestorId(request.getInvestorId());
//        investment.setAmount(request.getAmount());
//        investment.setStatus("PENDING");
//
//        Investment saved = investmentRepository.save(investment);
//
//        eventPublisher.publishInvestmentCreated(
//            saved.getId(), saved.getStartupId(),
//            saved.getInvestorId(), saved.getAmount());
//
//        logger.info("Investment created with id: {}", saved.getId());
//        return mapToResponse(saved);
//    }
//
//    // Fallback for createInvestment
//    public InvestmentResponse createInvestmentFallback(
//            InvestmentRequest request, Exception e) {
//        logger.error("Circuit breaker open for createInvestment: {}",
//            e.getMessage());
//        throw new RuntimeException(
//            "Investment service unavailable. Try again later.");
//    }
//
//    // Get by startup — cache result
//    @Cacheable(value = "investmentsByStartup", key = "#startupId")
//    @CircuitBreaker(name = "investmentService",
//        fallbackMethod = "getByStartupFallback")
//    public List<InvestmentResponse> getByStartupId(Long startupId) {
//        logger.info("Fetching investments for startupId: {}",
//            startupId);
//        return investmentRepository.findByStartupId(startupId)
//                .stream()
//                .map(this::mapToResponse)
//                .collect(Collectors.toList());
//    }
//
//    // Fallback for getByStartupId
//    public List<InvestmentResponse> getByStartupFallback(
//            Long startupId, Exception e) {
//        logger.error("Circuit breaker open for getByStartup: {}",
//            e.getMessage());
//        return new ArrayList<>();
//    }
//
//    // Get by investor — cache result
//    @Cacheable(value = "investmentsByInvestor", key = "#investorId")
//    @CircuitBreaker(name = "investmentService",
//        fallbackMethod = "getByInvestorFallback")
//    public List<InvestmentResponse> getByInvestorId(Long investorId) {
//        logger.info("Fetching investments for investorId: {}",
//            investorId);
//        return investmentRepository.findByInvestorId(investorId)
//                .stream()
//                .map(this::mapToResponse)
//                .collect(Collectors.toList());
//    }
//
//    // Fallback for getByInvestorId
//    public List<InvestmentResponse> getByInvestorFallback(
//            Long investorId, Exception e) {
//        logger.error("Circuit breaker open for getByInvestor: {}",
//            e.getMessage());
//        return new ArrayList<>();
//    }
//
//    // Approve — evict cache
//    @CacheEvict(value = {"investments", "investmentsByStartup",
//        "investmentsByInvestor"}, allEntries = true)
//    @CircuitBreaker(name = "investmentService",
//        fallbackMethod = "approveInvestmentFallback")
//    public InvestmentResponse approveInvestment(Long id) {
//        logger.info("Approving investment with id: {}", id);
//        Investment investment = investmentRepository.findById(id)
//                .orElseThrow(() -> new ResourceNotFoundException(
//                    "Investment not found with id: " + id));
//        investment.setStatus("APPROVED");
//        Investment updated = investmentRepository.save(investment);
//        logger.info("Investment approved with id: {}", id);
//        return mapToResponse(updated);
//    }
//
//    // Fallback for approveInvestment
//    public InvestmentResponse approveInvestmentFallback(
//            Long id, Exception e) {
//        logger.error("Circuit breaker open for approveInvestment: {}",
//            e.getMessage());
//        throw new RuntimeException(
//            "Investment service unavailable. Try again later.");
//    }
//
//    // Reject — evict cache
//    @CacheEvict(value = {"investments", "investmentsByStartup",
//        "investmentsByInvestor"}, allEntries = true)
//    @CircuitBreaker(name = "investmentService",
//        fallbackMethod = "rejectInvestmentFallback")
//    public InvestmentResponse rejectInvestment(Long id) {
//        logger.info("Rejecting investment with id: {}", id);
//        Investment investment = investmentRepository.findById(id)
//                .orElseThrow(() -> new ResourceNotFoundException(
//                    "Investment not found with id: " + id));
//        investment.setStatus("REJECTED");
//        Investment updated = investmentRepository.save(investment);
//        logger.info("Investment rejected with id: {}", id);
//        return mapToResponse(updated);
//    }
//
//    // Fallback for rejectInvestment
//    public InvestmentResponse rejectInvestmentFallback(
//            Long id, Exception e) {
//        logger.error("Circuit breaker open for rejectInvestment: {}",
//            e.getMessage());
//        throw new RuntimeException(
//            "Investment service unavailable. Try again later.");
//    }
//
//    // Get all — cache result
//    @Cacheable(value = "investments")
//    @CircuitBreaker(name = "investmentService",
//        fallbackMethod = "getAllInvestmentsFallback")
//    public List<InvestmentResponse> getAllInvestments() {
//        logger.info("Fetching all investments");
//        return investmentRepository.findAll()
//                .stream()
//                .map(this::mapToResponse)
//                .collect(Collectors.toList());
//    }
//
//    // Fallback for getAllInvestments
//    public List<InvestmentResponse> getAllInvestmentsFallback(
//            Exception e) {
//        logger.error("Circuit breaker open for getAllInvestments: {}",
//            e.getMessage());
//        return new ArrayList<>();
//    }
//
//    // Helper method
//    private InvestmentResponse mapToResponse(Investment investment) {
//        return new InvestmentResponse(
//                investment.getId(),
//                investment.getStartupId(),
//                investment.getInvestorId(),
//                investment.getAmount(),
//                investment.getStatus()
//        );
//    }
//}


package com.founderlink.investment.service;

import com.founderlink.investment.client.StartupClient;
import com.founderlink.investment.client.StartupResponse;
import com.founderlink.investment.client.UserClient;
import com.founderlink.investment.client.UserResponse;
import com.founderlink.investment.dto.InvestmentRequest;
import com.founderlink.investment.dto.InvestmentResponse;
import com.founderlink.investment.entity.Investment;
import com.founderlink.investment.event.EventPublisher;
import com.founderlink.investment.exception.InvalidInputException;
import com.founderlink.investment.exception.ResourceNotFoundException;
import com.founderlink.investment.repository.InvestmentRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Investment Service
 * Handles all investment operations with
 * Cache, Circuit Breaker and Feign Client
 */
@Service
public class InvestmentService {

    private static final Logger logger =
        LoggerFactory.getLogger(InvestmentService.class);

    @Autowired
    private InvestmentRepository investmentRepository;

    @Autowired
    private EventPublisher eventPublisher;

    // Feign Clients
    @Autowired
    private StartupClient startupClient;

    @Autowired
    private UserClient userClient;

    // ─── CREATE INVESTMENT ───

    @CacheEvict(value = {"investments", "investmentsByStartup",
        "investmentsByInvestor"}, allEntries = true)
    @CircuitBreaker(name = "investmentService",
        fallbackMethod = "createInvestmentFallback")
    public InvestmentResponse createInvestment(
            InvestmentRequest request) {
        logger.info("Creating investment for startupId: {}",
            request.getStartupId());

        // Validate fields
        if (request.getStartupId() == null) {
            throw new InvalidInputException(
                "Startup ID cannot be null!");
        }
        if (request.getInvestorId() == null) {
            throw new InvalidInputException(
                "Investor ID cannot be null!");
        }
        if (request.getAmount() == null || request.getAmount() <= 0) {
            throw new InvalidInputException(
                "Investment amount must be greater than 0!");
        }

        // Validate startup exists using Feign Client
        StartupResponse startup = startupClient
            .getStartupById(request.getStartupId());
        logger.info("Startup validated: {}", startup.getName());

        // Validate investor exists using Feign Client
        UserResponse investor = userClient
            .getUserById(request.getInvestorId());
        logger.info("Investor validated: {}", investor.getName());

        Investment investment = new Investment();
        investment.setStartupId(request.getStartupId());
        investment.setInvestorId(request.getInvestorId());
        investment.setAmount(request.getAmount());
        investment.setStatus("PENDING");

        Investment saved = investmentRepository.save(investment);

        eventPublisher.publishInvestmentCreated(
            saved.getId(), saved.getStartupId(),
            saved.getInvestorId(), saved.getAmount());

        logger.info("Investment created with id: {}", saved.getId());
        return mapToResponse(saved);
    }

    // Fallback for createInvestment
    public InvestmentResponse createInvestmentFallback(
            InvestmentRequest request, Exception e) {
        logger.error("Circuit breaker open for createInvestment: {}",
            e.getMessage());
        throw new RuntimeException(
            "Investment service unavailable. Try again later.");
    }

    // ─── GET BY STARTUP ───

    @Cacheable(value = "investmentsByStartup", key = "#startupId")
    @CircuitBreaker(name = "investmentService",
        fallbackMethod = "getByStartupFallback")
    public List<InvestmentResponse> getByStartupId(Long startupId) {
        logger.info("Fetching investments for startupId: {}",
            startupId);
        return investmentRepository.findByStartupId(startupId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<InvestmentResponse> getByStartupFallback(
            Long startupId, Exception e) {
        logger.error("Circuit breaker open for getByStartup: {}",
            e.getMessage());
        return new ArrayList<>();
    }

    // ─── GET BY INVESTOR ───

    @Cacheable(value = "investmentsByInvestor", key = "#investorId")
    @CircuitBreaker(name = "investmentService",
        fallbackMethod = "getByInvestorFallback")
    public List<InvestmentResponse> getByInvestorId(Long investorId) {
        logger.info("Fetching investments for investorId: {}",
            investorId);
        return investmentRepository.findByInvestorId(investorId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<InvestmentResponse> getByInvestorFallback(
            Long investorId, Exception e) {
        logger.error("Circuit breaker open for getByInvestor: {}",
            e.getMessage());
        return new ArrayList<>();
    }

    // ─── APPROVE INVESTMENT ───

    @CacheEvict(value = {"investments", "investmentsByStartup",
        "investmentsByInvestor"}, allEntries = true)
    @CircuitBreaker(name = "investmentService",
        fallbackMethod = "approveInvestmentFallback")
    public InvestmentResponse approveInvestment(Long id) {
        logger.info("Approving investment with id: {}", id);
        Investment investment = investmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Investment not found with id: " + id));
        investment.setStatus("APPROVED");
        Investment updated = investmentRepository.save(investment);
        logger.info("Investment approved with id: {}", id);
        return mapToResponse(updated);
    }

    public InvestmentResponse approveInvestmentFallback(
            Long id, Exception e) {
        logger.error("Circuit breaker open for approveInvestment: {}",
            e.getMessage());
        throw new RuntimeException(
            "Investment service unavailable. Try again later.");
    }

    // ─── REJECT INVESTMENT ───

    @CacheEvict(value = {"investments", "investmentsByStartup",
        "investmentsByInvestor"}, allEntries = true)
    @CircuitBreaker(name = "investmentService",
        fallbackMethod = "rejectInvestmentFallback")
    public InvestmentResponse rejectInvestment(Long id) {
        logger.info("Rejecting investment with id: {}", id);
        Investment investment = investmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Investment not found with id: " + id));
        investment.setStatus("REJECTED");
        Investment updated = investmentRepository.save(investment);
        logger.info("Investment rejected with id: {}", id);
        return mapToResponse(updated);
    }

    public InvestmentResponse rejectInvestmentFallback(
            Long id, Exception e) {
        logger.error("Circuit breaker open for rejectInvestment: {}",
            e.getMessage());
        throw new RuntimeException(
            "Investment service unavailable. Try again later.");
    }

    // ─── GET ALL INVESTMENTS ───

    @Cacheable(value = "investments")
    @CircuitBreaker(name = "investmentService",
        fallbackMethod = "getAllInvestmentsFallback")
    public List<InvestmentResponse> getAllInvestments() {
        logger.info("Fetching all investments");
        return investmentRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<InvestmentResponse> getAllInvestmentsFallback(
            Exception e) {
        logger.error("Circuit breaker open for getAllInvestments: {}",
            e.getMessage());
        return new ArrayList<>();
    }

    // ─── HELPER ───

    private InvestmentResponse mapToResponse(Investment investment) {
        return new InvestmentResponse(
                investment.getId(),
                investment.getStartupId(),
                investment.getInvestorId(),
                investment.getAmount(),
                investment.getStatus()
        );
    }
}