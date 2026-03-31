//package com.founderlink.user.controller;
//
//import com.founderlink.user.dto.UserProfileRequest;
//import com.founderlink.user.dto.UserProfileResponse;
//import com.founderlink.user.service.UserProfileService;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.List;
//
//@RestController
//@RequestMapping("/users")
//public class UserProfileController {
//
//    @Autowired
//    private UserProfileService userProfileService;
//
//    // Create profile
//    @PostMapping
//    public ResponseEntity<UserProfileResponse> createProfile(
//            @RequestBody UserProfileRequest request) {
//        return ResponseEntity.ok(userProfileService.createProfile(request));
//    }
//
//    // Get profile by ID
//    @GetMapping("/{id}")
//    public ResponseEntity<UserProfileResponse> getProfileById(@PathVariable Long id) {
//        return ResponseEntity.ok(userProfileService.getProfileById(id));
//    }
//
//    // Get all profiles
//    @GetMapping
//    public ResponseEntity<List<UserProfileResponse>> getAllProfiles() {
//        return ResponseEntity.ok(userProfileService.getAllProfiles());
//    }
//
//    // Update profile
//    @PutMapping("/{id}")
//    public ResponseEntity<UserProfileResponse> updateProfile(
//            @PathVariable Long id,
//            @RequestBody UserProfileRequest request) {
//        return ResponseEntity.ok(userProfileService.updateProfile(id, request));
//    }
//}

package com.founderlink.user.controller;

import com.founderlink.user.dto.UserProfileRequest;
import com.founderlink.user.dto.UserProfileResponse;
import com.founderlink.user.service.UserProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/users")
@Tag(name = "User Profile",
    description = "APIs for managing user profiles")
@SecurityRequirement(name = "Bearer Authentication")
public class UserProfileController {

    @Autowired
    private UserProfileService userProfileService;

    @Operation(
        summary = "Create user profile",
        description = "Create profile with personal and " +
            "professional details"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200",
            description = "✅ Profile created successfully"),
        @ApiResponse(responseCode = "400",
            description = "❌ Invalid input"),
        @ApiResponse(responseCode = "409",
            description = "❌ Profile already exists")
    })
    @PostMapping
    public ResponseEntity<UserProfileResponse> createProfile(
            @Parameter(description = "Profile details",
                required = true)
            @RequestBody UserProfileRequest request) {
        return ResponseEntity.ok(
            userProfileService.createProfile(request));
    }

    @Operation(
        summary = "Get profile by ID",
        description = "Retrieve user profile by ID"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200",
            description = "✅ Profile found"),
        @ApiResponse(responseCode = "404",
            description = "❌ Profile not found")
    })
    @GetMapping("/{id}")
    public ResponseEntity<UserProfileResponse> getProfileById(
            @Parameter(description = "Profile ID", required = true)
            @PathVariable Long id) {
        return ResponseEntity.ok(
            userProfileService.getProfileById(id));
    }

    @Operation(
        summary = "Get all profiles",
        description = "Retrieve all user profiles"
    )
    @ApiResponse(responseCode = "200",
        description = "✅ List of all profiles")
    @GetMapping
    public ResponseEntity<List<UserProfileResponse>> getAllProfiles() {
        return ResponseEntity.ok(
            userProfileService.getAllProfiles());
    }

    @Operation(
        summary = "Update profile",
        description = "Update existing user profile by ID"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200",
            description = "✅ Profile updated"),
        @ApiResponse(responseCode = "404",
            description = "❌ Profile not found")
    })
    @PutMapping("/{id}")
    public ResponseEntity<UserProfileResponse> updateProfile(
            @Parameter(description = "Profile ID", required = true)
            @PathVariable Long id,
            @Parameter(description = "Updated details",
                required = true)
            @RequestBody UserProfileRequest request) {
        return ResponseEntity.ok(
            userProfileService.updateProfile(id, request));
    }
}