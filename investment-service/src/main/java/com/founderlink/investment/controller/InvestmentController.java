//package com.founderlink.investment.controller;
//
//import com.founderlink.investment.dto.InvestmentRequest;
//import com.founderlink.investment.dto.InvestmentResponse;
//import com.founderlink.investment.service.InvestmentService;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.List;
//
//@RestController
//@RequestMapping("/investments")
//public class InvestmentController {
//
//    @Autowired
//    private InvestmentService investmentService;
//
//    // Create investment
//    @PostMapping
//    public ResponseEntity<InvestmentResponse> createInvestment(
//            @RequestBody InvestmentRequest request) {
//        return ResponseEntity.ok(investmentService.createInvestment(request));
//    }
//
//    // Get all investments
//    @GetMapping
//    public ResponseEntity<List<InvestmentResponse>> getAllInvestments() {
//        return ResponseEntity.ok(investmentService.getAllInvestments());
//    }
//
//    // Get investments by startup
//    @GetMapping("/startup/{startupId}")
//    public ResponseEntity<List<InvestmentResponse>> getByStartupId(
//            @PathVariable Long startupId) {
//        return ResponseEntity.ok(investmentService.getByStartupId(startupId));
//    }
//
//    // Get investments by investor
//    @GetMapping("/investor/{investorId}")
//    public ResponseEntity<List<InvestmentResponse>> getByInvestorId(
//            @PathVariable Long investorId) {
//        return ResponseEntity.ok(investmentService.getByInvestorId(investorId));
//    }
//
//    // Approve investment
//    @PutMapping("/{id}/approve")
//    public ResponseEntity<InvestmentResponse> approveInvestment(
//            @PathVariable Long id) {
//        return ResponseEntity.ok(investmentService.approveInvestment(id));
//    }
//
//    // Reject investment
//    @PutMapping("/{id}/reject")
//    public ResponseEntity<InvestmentResponse> rejectInvestment(
//            @PathVariable Long id) {
//        return ResponseEntity.ok(investmentService.rejectInvestment(id));
//    }
//}


package com.founderlink.investment.controller;

import com.founderlink.investment.dto.InvestmentRequest;
import com.founderlink.investment.dto.InvestmentResponse;
import com.founderlink.investment.service.InvestmentService;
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
@RequestMapping("/investments")
@Tag(name = "Investment",
    description = "APIs for managing investments")
@SecurityRequirement(name = "Bearer Authentication")
public class InvestmentController {

    @Autowired
    private InvestmentService investmentService;

    @Operation(
        summary = "Create investment",
        description = "Create new investment. " +
            "Status auto-set to PENDING"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200",
            description = "✅ Investment created"),
        @ApiResponse(responseCode = "400",
            description = "❌ Invalid input")
    })
    @PostMapping
    public ResponseEntity<InvestmentResponse> createInvestment(
            @Parameter(description = "Investment details",
                required = true)
            @RequestBody InvestmentRequest request) {
        return ResponseEntity.ok(
            investmentService.createInvestment(request));
    }

    @Operation(
        summary = "Get all investments",
        description = "Get all investments — cached"
    )
    @ApiResponse(responseCode = "200",
        description = "✅ List of investments")
    @GetMapping
    public ResponseEntity<List<InvestmentResponse>> getAllInvestments() {
        return ResponseEntity.ok(
            investmentService.getAllInvestments());
    }

    @Operation(
        summary = "Get by startup",
        description = "Get all investments for a startup"
    )
    @ApiResponse(responseCode = "200",
        description = "✅ List of investments")
    @GetMapping("/startup/{startupId}")
    public ResponseEntity<List<InvestmentResponse>> getByStartupId(
            @Parameter(description = "Startup ID", required = true)
            @PathVariable Long startupId) {
        return ResponseEntity.ok(
            investmentService.getByStartupId(startupId));
    }

    @Operation(
        summary = "Get by investor",
        description = "Get all investments by an investor"
    )
    @ApiResponse(responseCode = "200",
        description = "✅ List of investments")
    @GetMapping("/investor/{investorId}")
    public ResponseEntity<List<InvestmentResponse>> getByInvestorId(
            @Parameter(description = "Investor ID", required = true)
            @PathVariable Long investorId) {
        return ResponseEntity.ok(
            investmentService.getByInvestorId(investorId));
    }

    @Operation(
        summary = "Approve investment",
        description = "Approve investment — " +
            "status changes PENDING → APPROVED"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200",
            description = "✅ Investment approved"),
        @ApiResponse(responseCode = "404",
            description = "❌ Investment not found")
    })
    @PutMapping("/{id}/approve")
    public ResponseEntity<InvestmentResponse> approveInvestment(
            @Parameter(description = "Investment ID", required = true)
            @PathVariable Long id) {
        return ResponseEntity.ok(
            investmentService.approveInvestment(id));
    }

    @Operation(
        summary = "Reject investment",
        description = "Reject investment — " +
            "status changes PENDING → REJECTED"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200",
            description = "✅ Investment rejected"),
        @ApiResponse(responseCode = "404",
            description = "❌ Investment not found")
    })
    @PutMapping("/{id}/reject")
    public ResponseEntity<InvestmentResponse> rejectInvestment(
            @Parameter(description = "Investment ID", required = true)
            @PathVariable Long id) {
        return ResponseEntity.ok(
            investmentService.rejectInvestment(id));
    }
}