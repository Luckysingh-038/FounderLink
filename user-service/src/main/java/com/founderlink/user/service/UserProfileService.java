package com.founderlink.user.service;

import com.founderlink.user.dto.UserProfileRequest;
import com.founderlink.user.dto.UserProfileResponse;
import com.founderlink.user.entity.UserProfile;
import com.founderlink.user.exception.DuplicateResourceException;
import com.founderlink.user.exception.ResourceNotFoundException;
import com.founderlink.user.repository.UserProfileRepository;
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
public class UserProfileService {

    private static final Logger logger =
        LoggerFactory.getLogger(UserProfileService.class);

    @Autowired
    private UserProfileRepository userProfileRepository;

    // Create profile — evict cache
    @CacheEvict(value = {"userProfiles",
        "userProfileById"}, allEntries = true)
    @CircuitBreaker(name = "userService",
        fallbackMethod = "createProfileFallback")
    public UserProfileResponse createProfile(
            UserProfileRequest request) {
        logger.info("Creating profile for email: {}",
            request.getEmail());

        if (request.getName() == null || request.getName().isEmpty()) {
            throw new RuntimeException("Name cannot be empty!");
        }
        if (request.getEmail() == null ||
                request.getEmail().isEmpty()) {
            throw new RuntimeException("Email cannot be empty!");
        }
        if (userProfileRepository.findByEmail(
                request.getEmail()).isPresent()) {
            logger.warn("Profile exists for: {}", request.getEmail());
            throw new DuplicateResourceException(
                "Profile already exists for this email!");
        }

        UserProfile profile = new UserProfile();
        profile.setUserId(request.getUserId());
        profile.setName(request.getName());
        profile.setEmail(request.getEmail());
        profile.setBio(request.getBio());
        profile.setSkills(request.getSkills());
        profile.setExperience(request.getExperience());
        profile.setPortfolioLink(request.getPortfolioLink());
        profile.setRole(request.getRole());

        UserProfile saved = userProfileRepository.save(profile);
        logger.info("Profile created for: {}", request.getEmail());
        return mapToResponse(saved);
    }

    // Fallback for createProfile
    public UserProfileResponse createProfileFallback(
            UserProfileRequest request, Exception e) {
        rethrowIfKnownBusinessException(e);
        logger.error("Circuit breaker open for createProfile: {}",
            e.getMessage());
        throw new RuntimeException(
            "User service unavailable. Please try again later.");
    }

    // Get by ID — cache result
    @Cacheable(value = "userProfileById", key = "#id")
    @CircuitBreaker(name = "userService",
        fallbackMethod = "getProfileByIdFallback")
    public UserProfileResponse getProfileById(Long id) {
        logger.info("Fetching profile with id: {}", id);
        UserProfile profile = userProfileRepository.findById(id)
                .orElseThrow(() -> {
                    logger.error("Profile not found: {}", id);
                    return new ResourceNotFoundException(
                        "Profile not found with id: " + id);
                });
        return mapToResponse(profile);
    }

    // Fallback for getProfileById
    public UserProfileResponse getProfileByIdFallback(
            Long id, Exception e) {
        rethrowIfKnownBusinessException(e);
        logger.error("Circuit breaker open for getProfileById: {}",
            e.getMessage());
        throw new RuntimeException(
            "User service unavailable. Please try again later.");
    }

    // Get all — cache result
    @Cacheable(value = "userProfiles")
    @CircuitBreaker(name = "userService",
        fallbackMethod = "getAllProfilesFallback")
    public List<UserProfileResponse> getAllProfiles() {
        logger.info("Fetching all profiles");
        return userProfileRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // Fallback for getAllProfiles
    public List<UserProfileResponse> getAllProfilesFallback(
            Exception e) {
        rethrowIfKnownBusinessException(e);
        logger.error("Circuit breaker open for getAllProfiles: {}",
            e.getMessage());
        return new ArrayList<>();
    }

    // Update — evict cache
    @CacheEvict(value = {"userProfiles",
        "userProfileById"}, allEntries = true)
    @CircuitBreaker(name = "userService",
        fallbackMethod = "updateProfileFallback")
    public UserProfileResponse updateProfile(Long id,
            UserProfileRequest request) {
        logger.info("Updating profile with id: {}", id);
        UserProfile profile = userProfileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Profile not found with id: " + id));

        profile.setName(request.getName());
        profile.setBio(request.getBio());
        profile.setSkills(request.getSkills());
        profile.setExperience(request.getExperience());
        profile.setPortfolioLink(request.getPortfolioLink());

        UserProfile updated = userProfileRepository.save(profile);
        logger.info("Profile updated with id: {}", id);
        return mapToResponse(updated);
    }

    // Fallback for updateProfile
    public UserProfileResponse updateProfileFallback(
            Long id, UserProfileRequest request, Exception e) {
        rethrowIfKnownBusinessException(e);
        logger.error("Circuit breaker open for updateProfile: {}",
            e.getMessage());
        throw new RuntimeException(
            "User service unavailable. Please try again later.");
    }

    /** Preserves correct HTTP semantics when the circuit breaker fallback runs after a business failure. */
    private static void rethrowIfKnownBusinessException(Exception e) {
        if (e instanceof DuplicateResourceException) {
            throw (DuplicateResourceException) e;
        }
        if (e instanceof ResourceNotFoundException) {
            throw (ResourceNotFoundException) e;
        }
    }

    // Helper method
    private UserProfileResponse mapToResponse(UserProfile profile) {
        return new UserProfileResponse(
                profile.getId(),
                profile.getUserId(),
                profile.getName(),
                profile.getEmail(),
                profile.getBio(),
                profile.getSkills(),
                profile.getExperience(),
                profile.getPortfolioLink(),
                profile.getRole()
        );
    }
}