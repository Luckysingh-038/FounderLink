//package com.founderlink.auth.controller;
//
//import com.founderlink.auth.dto.AuthResponse;
//import com.founderlink.auth.dto.LoginRequest;
//import com.founderlink.auth.dto.RegisterRequest;
//import com.founderlink.auth.service.AuthService;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//
//@RestController
//@RequestMapping("/auth")
//public class AuthController {
//
//    @Autowired
//    private AuthService authService;
//
//    @PostMapping("/register")
//    public ResponseEntity<AuthResponse> register(@RequestBody RegisterRequest request) {
//        return ResponseEntity.ok(authService.register(request));
//    }
//
//    @PostMapping("/login")
//    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request) {
//        return ResponseEntity.ok(authService.login(request));
//    }
//}

package com.founderlink.auth.controller;

import com.founderlink.auth.dto.AuthResponse;
import com.founderlink.auth.dto.LoginRequest;
import com.founderlink.auth.dto.RegisterRequest;
import com.founderlink.auth.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/auth")
@Tag(name = "Authentication",
    description = "APIs for user registration and login")
public class AuthController {

    @Autowired
    private AuthService authService;

    @Operation(
        summary = "Register new user",
        description = "Register with name, email, password and role. " +
            "Roles: ROLE_FOUNDER, ROLE_INVESTOR, " +
            "ROLE_COFOUNDER, ROLE_ADMIN"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200",
            description = "✅ User registered — returns JWT token"),
        @ApiResponse(responseCode = "400",
            description = "❌ Invalid input"),
        @ApiResponse(responseCode = "409",
            description = "❌ Email already registered")
    })
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(
            @Parameter(description = "Registration details",
                required = true)
            @RequestBody RegisterRequest request) {
        return ResponseEntity.ok(authService.register(request));
    }

    @Operation(
        summary = "Login user",
        description = "Login with email and password. " +
            "Copy the JWT token and use it in " +
            "Authorization: Bearer <token>"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200",
            description = "✅ Login successful — returns JWT token"),
        @ApiResponse(responseCode = "400",
            description = "❌ Invalid password"),
        @ApiResponse(responseCode = "404",
            description = "❌ User not found")
    })
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Parameter(description = "Login credentials",
                required = true)
            @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }
}