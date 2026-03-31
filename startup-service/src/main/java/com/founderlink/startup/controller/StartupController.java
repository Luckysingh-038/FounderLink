//package com.founderlink.startup.controller;
//
//import com.founderlink.startup.dto.StartupRequest;
//import com.founderlink.startup.dto.StartupResponse;
//import com.founderlink.startup.service.StartupService;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.List;
//
//@RestController
//@RequestMapping("/startups")
//public class StartupController {
//
//    @Autowired
//    private StartupService startupService;
//
//    // Create startup
//    @PostMapping
//    public ResponseEntity<StartupResponse> createStartup(
//            @RequestBody StartupRequest request) {
//        return ResponseEntity.ok(startupService.createStartup(request));
//    }
//
//    // Get all startups
//    @GetMapping
//    public ResponseEntity<List<StartupResponse>> getAllStartups() {
//        return ResponseEntity.ok(startupService.getAllStartups());
//    }
//
//    // Get startup by ID
//    @GetMapping("/{id}")
//    public ResponseEntity<StartupResponse> getStartupById(
//            @PathVariable Long id) {
//        return ResponseEntity.ok(startupService.getStartupById(id));
//    }
//
//    // Update startup
//    @PutMapping("/{id}")
//    public ResponseEntity<StartupResponse> updateStartup(
//            @PathVariable Long id,
//            @RequestBody StartupRequest request) {
//        return ResponseEntity.ok(startupService.updateStartup(id, request));
//    }
//
//    // Delete startup
//    @DeleteMapping("/{id}")
//    public ResponseEntity<String> deleteStartup(@PathVariable Long id) {
//        return ResponseEntity.ok(startupService.deleteStartup(id));
//    }
//
//    // Search by industry
//    @GetMapping("/industry/{industry}")
//    public ResponseEntity<List<StartupResponse>> getByIndustry(
//            @PathVariable String industry) {
//        return ResponseEntity.ok(startupService.getByIndustry(industry));
//    }
//
//    // Search by stage
//    @GetMapping("/stage/{stage}")
//    public ResponseEntity<List<StartupResponse>> getByStage(
//            @PathVariable String stage) {
//        return ResponseEntity.ok(startupService.getByStage(stage));
//    }
//}




package com.founderlink.startup.controller;

import com.founderlink.startup.dto.StartupRequest;
import com.founderlink.startup.dto.StartupResponse;
import com.founderlink.startup.service.StartupService;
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
@RequestMapping("/startups")
@Tag(name = "Startup",
    description = "APIs for managing startup ideas")
@SecurityRequirement(name = "Bearer Authentication")
public class StartupController {

    @Autowired
    private StartupService startupService;

    @Operation(
        summary = "Create startup",
        description = "Create new startup. " +
            "Stage values: IDEA, MVP, EARLY_TRACTION, SCALING"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200",
            description = "✅ Startup created"),
        @ApiResponse(responseCode = "400",
            description = "❌ Invalid input")
    })
    @PostMapping
    public ResponseEntity<StartupResponse> createStartup(
            @Parameter(description = "Startup details",
                required = true)
            @RequestBody StartupRequest request) {
        return ResponseEntity.ok(
            startupService.createStartup(request));
    }

    @Operation(
        summary = "Get all startups",
        description = "Get all startups — cached for performance"
    )
    @ApiResponse(responseCode = "200",
        description = "✅ List of startups")
    @GetMapping
    public ResponseEntity<List<StartupResponse>> getAllStartups() {
        return ResponseEntity.ok(startupService.getAllStartups());
    }

    @Operation(
        summary = "Get startup by ID",
        description = "Get specific startup by ID"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200",
            description = "✅ Startup found"),
        @ApiResponse(responseCode = "404",
            description = "❌ Startup not found")
    })
    @GetMapping("/{id}")
    public ResponseEntity<StartupResponse> getStartupById(
            @Parameter(description = "Startup ID", required = true)
            @PathVariable Long id) {
        return ResponseEntity.ok(
            startupService.getStartupById(id));
    }

    @Operation(
        summary = "Update startup",
        description = "Update existing startup by ID"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200",
            description = "✅ Startup updated"),
        @ApiResponse(responseCode = "404",
            description = "❌ Startup not found")
    })
    @PutMapping("/{id}")
    public ResponseEntity<StartupResponse> updateStartup(
            @Parameter(description = "Startup ID", required = true)
            @PathVariable Long id,
            @Parameter(description = "Updated details",
                required = true)
            @RequestBody StartupRequest request) {
        return ResponseEntity.ok(
            startupService.updateStartup(id, request));
    }

    @Operation(
        summary = "Delete startup",
        description = "Delete startup by ID"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200",
            description = "✅ Startup deleted"),
        @ApiResponse(responseCode = "404",
            description = "❌ Startup not found")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteStartup(
            @Parameter(description = "Startup ID", required = true)
            @PathVariable Long id) {
        return ResponseEntity.ok(startupService.deleteStartup(id));
    }

    @Operation(
        summary = "Search by industry",
        description = "Search startups by industry name"
    )
    @ApiResponse(responseCode = "200",
        description = "✅ List of startups in industry")
    @GetMapping("/industry/{industry}")
    public ResponseEntity<List<StartupResponse>> getByIndustry(
            @Parameter(description = "Industry name",
                required = true)
            @PathVariable String industry) {
        return ResponseEntity.ok(
            startupService.getByIndustry(industry));
    }

    @Operation(
        summary = "Search by stage",
        description = "Search startups by stage: " +
            "IDEA / MVP / EARLY_TRACTION / SCALING"
    )
    @ApiResponse(responseCode = "200",
        description = "✅ List of startups in stage")
    @GetMapping("/stage/{stage}")
    public ResponseEntity<List<StartupResponse>> getByStage(
            @Parameter(description = "Stage name", required = true)
            @PathVariable String stage) {
        return ResponseEntity.ok(startupService.getByStage(stage));
    }
}