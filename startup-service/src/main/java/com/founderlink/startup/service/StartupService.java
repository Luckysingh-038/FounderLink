//package com.founderlink.startup.service;
//
//import com.founderlink.startup.dto.StartupRequest;
//import com.founderlink.startup.dto.StartupResponse;
//import com.founderlink.startup.entity.Startup;
//import com.founderlink.startup.event.EventPublisher;
//import com.founderlink.startup.exception.ResourceNotFoundException;
//import com.founderlink.startup.repository.StartupRepository;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//
//import java.util.List;
//import java.util.stream.Collectors;
//
//@Service
//public class StartupService {
//
//    // Logger
//    private static final Logger logger = LoggerFactory.getLogger(StartupService.class);
//
//    @Autowired
//    private StartupRepository startupRepository;
//    
//    @Autowired
//    private EventPublisher eventPublisher;
//
//    // Create startup
//    public StartupResponse createStartup(StartupRequest request) {
//
//        logger.info("Creating startup: {}", request.getName());
//
//        // Validate name
//        if (request.getName() == null || request.getName().isEmpty()) {
//            throw new RuntimeException("Startup name cannot be empty!");
//        }
//
//        // Validate funding goal
//        if (request.getFundingGoal() == null || request.getFundingGoal() <= 0) {
//            throw new RuntimeException("Funding goal must be greater than 0!");
//        }
//
//        // Validate stage
//        if (request.getStage() == null || request.getStage().isEmpty()) {
//            throw new RuntimeException("Stage cannot be empty!");
//        }
//
//        Startup startup = new Startup();
//        startup.setName(request.getName());
//        startup.setDescription(request.getDescription());
//        startup.setIndustry(request.getIndustry());
//        startup.setProblemStatement(request.getProblemStatement());
//        startup.setSolution(request.getSolution());
//        startup.setFundingGoal(request.getFundingGoal());
//        startup.setStage(request.getStage());
//        startup.setFounderId(request.getFounderId());
//
//        Startup saved = startupRepository.save(startup);
//        
//        eventPublisher.publishStartupCreated(
//        	    saved.getId(),
//        	    saved.getFounderId(),
//        	    saved.getIndustry(),
//        	    saved.getFundingGoal()
//        	);
//        logger.info("Startup created successfully with id: {}", saved.getId());
//        return mapToResponse(saved);
//    }
//
//    // Get all startups
//    public List<StartupResponse> getAllStartups() {
//        logger.info("Fetching all startups");
//        return startupRepository.findAll()
//                .stream()
//                .map(this::mapToResponse)
//                .collect(Collectors.toList());
//    }
//
//    // Get startup by ID
//    public StartupResponse getStartupById(Long id) {
//        logger.info("Fetching startup with id: {}", id);
//        Startup startup = startupRepository.findById(id)
//                .orElseThrow(() -> {
//                    logger.error("Startup not found with id: {}", id);
//                    return new ResourceNotFoundException("Startup not found with id: " + id);
//                });
//        return mapToResponse(startup);
//    }
//
//    // Update startup
//    public StartupResponse updateStartup(Long id, StartupRequest request) {
//        logger.info("Updating startup with id: {}", id);
//        Startup startup = startupRepository.findById(id)
//                .orElseThrow(() -> {
//                    logger.error("Startup not found with id: {}", id);
//                    return new ResourceNotFoundException("Startup not found with id: " + id);
//                });
//
//        startup.setName(request.getName());
//        startup.setDescription(request.getDescription());
//        startup.setIndustry(request.getIndustry());
//        startup.setProblemStatement(request.getProblemStatement());
//        startup.setSolution(request.getSolution());
//        startup.setFundingGoal(request.getFundingGoal());
//        startup.setStage(request.getStage());
//
//        Startup updated = startupRepository.save(startup);
//        logger.info("Startup updated successfully with id: {}", id);
//        return mapToResponse(updated);
//    }
//
//    // Delete startup
//    public String deleteStartup(Long id) {
//        logger.info("Deleting startup with id: {}", id);
//        startupRepository.findById(id)
//                .orElseThrow(() -> {
//                    logger.error("Startup not found with id: {}", id);
//                    return new ResourceNotFoundException("Startup not found with id: " + id);
//                });
//        startupRepository.deleteById(id);
//        logger.info("Startup deleted successfully with id: {}", id);
//        return "Startup deleted successfully!";
//    }
//
//    // Search by industry
//    public List<StartupResponse> getByIndustry(String industry) {
//        logger.info("Fetching startups by industry: {}", industry);
//        return startupRepository.findByIndustry(industry)
//                .stream()
//                .map(this::mapToResponse)
//                .collect(Collectors.toList());
//    }
//
//    // Search by stage
//    public List<StartupResponse> getByStage(String stage) {
//        logger.info("Fetching startups by stage: {}", stage);
//        return startupRepository.findByStage(stage)
//                .stream()
//                .map(this::mapToResponse)
//                .collect(Collectors.toList());
//    }
//
//    // Helper method
//    private StartupResponse mapToResponse(Startup startup) {
//        return new StartupResponse(
//                startup.getId(),
//                startup.getName(),
//                startup.getDescription(),
//                startup.getIndustry(),
//                startup.getProblemStatement(),
//                startup.getSolution(),
//                startup.getFundingGoal(),
//                startup.getStage(),
//                startup.getFounderId()
//        );
//    }
//}


package com.founderlink.startup.service;

import com.founderlink.startup.dto.StartupRequest;
import com.founderlink.startup.dto.StartupResponse;
import com.founderlink.startup.entity.Startup;
import com.founderlink.startup.event.EventPublisher;
import com.founderlink.startup.exception.ResourceNotFoundException;
import com.founderlink.startup.repository.StartupRepository;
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

@Service
public class StartupService {

    private static final Logger logger =
        LoggerFactory.getLogger(StartupService.class);

    @Autowired
    private StartupRepository startupRepository;

    @Autowired
    private EventPublisher eventPublisher;

    // Create startup — evict cache
    @CacheEvict(value = {"startups", "startupsByIndustry",
        "startupsByStage"}, allEntries = true)
    @CircuitBreaker(name = "startupService",
        fallbackMethod = "createStartupFallback")
    public StartupResponse createStartup(StartupRequest request) {
        logger.info("Creating startup: {}", request.getName());

        if (request.getName() == null || request.getName().isEmpty()) {
            throw new RuntimeException("Startup name cannot be empty!");
        }
        if (request.getFundingGoal() == null ||
                request.getFundingGoal() <= 0) {
            throw new RuntimeException(
                "Funding goal must be greater than 0!");
        }
        if (request.getStage() == null || request.getStage().isEmpty()) {
            throw new RuntimeException("Stage cannot be empty!");
        }

        Startup startup = new Startup();
        startup.setName(request.getName());
        startup.setDescription(request.getDescription());
        startup.setIndustry(request.getIndustry());
        startup.setProblemStatement(request.getProblemStatement());
        startup.setSolution(request.getSolution());
        startup.setFundingGoal(request.getFundingGoal());
        startup.setStage(request.getStage());
        startup.setFounderId(request.getFounderId());

        Startup saved = startupRepository.save(startup);

        eventPublisher.publishStartupCreated(
            saved.getId(), saved.getFounderId(),
            saved.getIndustry(), saved.getFundingGoal());

        logger.info("Startup created with id: {}", saved.getId());
        return mapToResponse(saved);
    }

    // Fallback for createStartup
    public StartupResponse createStartupFallback(
            StartupRequest request, Exception e) {
        logger.error("Circuit breaker open for createStartup: {}",
            e.getMessage());
        throw new RuntimeException(
            "Startup service is currently unavailable. " +
            "Please try again later.");
    }

    // Get all startups — cache result
    @Cacheable(value = "startups")
    @CircuitBreaker(name = "startupService",
        fallbackMethod = "getAllStartupsFallback")
    public List<StartupResponse> getAllStartups() {
        logger.info("Fetching all startups from DB");
        return startupRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // Fallback for getAllStartups
    public List<StartupResponse> getAllStartupsFallback(Exception e) {
        logger.error("Circuit breaker open for getAllStartups: {}",
            e.getMessage());
        return new ArrayList<>();
    }

    // Get startup by ID — cache result
    @Cacheable(value = "startupById", key = "#id")
    @CircuitBreaker(name = "startupService",
        fallbackMethod = "getStartupByIdFallback")
    public StartupResponse getStartupById(Long id) {
        logger.info("Fetching startup with id: {}", id);
        Startup startup = startupRepository.findById(id)
                .orElseThrow(() -> {
                    logger.error("Startup not found with id: {}", id);
                    return new ResourceNotFoundException(
                        "Startup not found with id: " + id);
                });
        return mapToResponse(startup);
    }

    // Fallback for getStartupById
    public StartupResponse getStartupByIdFallback(
            Long id, Exception e) {
        logger.error("Circuit breaker open for getStartupById: {}",
            e.getMessage());
        throw new RuntimeException(
            "Startup service unavailable. Please try again later.");
    }

    // Update startup — evict cache
    @CacheEvict(value = {"startups", "startupById",
        "startupsByIndustry", "startupsByStage"}, allEntries = true)
    @CircuitBreaker(name = "startupService",
        fallbackMethod = "updateStartupFallback")
    public StartupResponse updateStartup(Long id,
            StartupRequest request) {
        logger.info("Updating startup with id: {}", id);
        Startup startup = startupRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Startup not found with id: " + id));

        startup.setName(request.getName());
        startup.setDescription(request.getDescription());
        startup.setIndustry(request.getIndustry());
        startup.setProblemStatement(request.getProblemStatement());
        startup.setSolution(request.getSolution());
        startup.setFundingGoal(request.getFundingGoal());
        startup.setStage(request.getStage());

        Startup updated = startupRepository.save(startup);
        logger.info("Startup updated with id: {}", id);
        return mapToResponse(updated);
    }

    // Fallback for updateStartup
    public StartupResponse updateStartupFallback(
            Long id, StartupRequest request, Exception e) {
        logger.error("Circuit breaker open for updateStartup: {}",
            e.getMessage());
        throw new RuntimeException(
            "Startup service unavailable. Please try again later.");
    }

    // Delete startup — evict cache
    @CacheEvict(value = {"startups", "startupById",
        "startupsByIndustry", "startupsByStage"}, allEntries = true)
    public String deleteStartup(Long id) {
        logger.info("Deleting startup with id: {}", id);
        startupRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Startup not found with id: " + id));
        startupRepository.deleteById(id);
        logger.info("Startup deleted with id: {}", id);
        return "Startup deleted successfully!";
    }

    // Get by industry — cache result
    @Cacheable(value = "startupsByIndustry", key = "#industry")
    @CircuitBreaker(name = "startupService",
        fallbackMethod = "getByIndustryFallback")
    public List<StartupResponse> getByIndustry(String industry) {
        logger.info("Fetching startups by industry: {}", industry);
        return startupRepository.findByIndustry(industry)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // Fallback for getByIndustry
    public List<StartupResponse> getByIndustryFallback(
            String industry, Exception e) {
        logger.error("Circuit breaker open for getByIndustry: {}",
            e.getMessage());
        return new ArrayList<>();
    }

    // Get by stage — cache result
    @Cacheable(value = "startupsByStage", key = "#stage")
    @CircuitBreaker(name = "startupService",
        fallbackMethod = "getByIndustryFallback")
    public List<StartupResponse> getByStage(String stage) {
        logger.info("Fetching startups by stage: {}", stage);
        return startupRepository.findByStage(stage)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // Fallback for getByStage
    public List<StartupResponse> getByStageFallback(
            String stage, Exception e) {
        logger.error("Circuit breaker open for getByStage: {}",
            e.getMessage());
        return new ArrayList<>();
    }

    // Helper method
    private StartupResponse mapToResponse(Startup startup) {
        return new StartupResponse(
                startup.getId(),
                startup.getName(),
                startup.getDescription(),
                startup.getIndustry(),
                startup.getProblemStatement(),
                startup.getSolution(),
                startup.getFundingGoal(),
                startup.getStage(),
                startup.getFounderId()
        );
    }
}

