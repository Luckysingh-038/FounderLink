//package com.founderlink.team.controller;
//
//import com.founderlink.team.dto.TeamRequest;
//import com.founderlink.team.dto.TeamResponse;
//import com.founderlink.team.service.TeamService;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.List;
//
//@RestController
//@RequestMapping("/teams")
//public class TeamController {
//
//    @Autowired
//    private TeamService teamService;
//
//    // Invite co-founder
//    @PostMapping("/invite")
//    public ResponseEntity<TeamResponse> inviteMember(
//            @RequestBody TeamRequest request) {
//        return ResponseEntity.ok(teamService.inviteMember(request));
//    }
//
//    // Accept invitation
//    @PutMapping("/accept/{id}")
//    public ResponseEntity<TeamResponse> acceptInvitation(
//            @PathVariable Long id) {
//        return ResponseEntity.ok(teamService.acceptInvitation(id));
//    }
//
//    // Get team by startup
//    @GetMapping("/startup/{startupId}")
//    public ResponseEntity<List<TeamResponse>> getTeamByStartup(
//            @PathVariable Long startupId) {
//        return ResponseEntity.ok(teamService.getTeamByStartup(startupId));
//    }
//
//    // Get teams by user
//    @GetMapping("/user/{userId}")
//    public ResponseEntity<List<TeamResponse>> getTeamByUser(
//            @PathVariable Long userId) {
//        return ResponseEntity.ok(teamService.getTeamByUser(userId));
//    }
//
//    // Get all members
//    @GetMapping
//    public ResponseEntity<List<TeamResponse>> getAllMembers() {
//        return ResponseEntity.ok(teamService.getAllMembers());
//    }
//}



package com.founderlink.team.controller;

import com.founderlink.team.dto.TeamRequest;
import com.founderlink.team.dto.TeamResponse;
import com.founderlink.team.service.TeamService;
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
@RequestMapping("/teams")
@Tag(name = "Team",
    description = "APIs for managing startup teams")
@SecurityRequirement(name = "Bearer Authentication")
public class TeamController {

    @Autowired
    private TeamService teamService;

    @Operation(
        summary = "Invite co-founder",
        description = "Invite user to startup team. " +
            "Roles: CTO, CPO, MARKETING_HEAD, ENGINEERING_LEAD. " +
            "Status auto-set to PENDING"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200",
            description = "✅ Invitation sent"),
        @ApiResponse(responseCode = "400",
            description = "❌ Invalid input")
    })
    @PostMapping("/invite")
    public ResponseEntity<TeamResponse> inviteMember(
            @Parameter(description = "Invitation details",
                required = true)
            @RequestBody TeamRequest request) {
        return ResponseEntity.ok(teamService.inviteMember(request));
    }

    @Operation(
        summary = "Accept invitation",
        description = "Accept team invitation — " +
            "status changes PENDING → ACCEPTED"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200",
            description = "✅ Invitation accepted"),
        @ApiResponse(responseCode = "404",
            description = "❌ Invitation not found")
    })
    @PutMapping("/accept/{id}")
    public ResponseEntity<TeamResponse> acceptInvitation(
            @Parameter(description = "Invitation ID", required = true)
            @PathVariable Long id) {
        return ResponseEntity.ok(teamService.acceptInvitation(id));
    }

    @Operation(
        summary = "Get team by startup",
        description = "Get all members of a startup team"
    )
    @ApiResponse(responseCode = "200",
        description = "✅ List of team members")
    @GetMapping("/startup/{startupId}")
    public ResponseEntity<List<TeamResponse>> getTeamByStartup(
            @Parameter(description = "Startup ID", required = true)
            @PathVariable Long startupId) {
        return ResponseEntity.ok(
            teamService.getTeamByStartup(startupId));
    }

    @Operation(
        summary = "Get teams by user",
        description = "Get all teams a user belongs to"
    )
    @ApiResponse(responseCode = "200",
        description = "✅ List of teams")
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<TeamResponse>> getTeamByUser(
            @Parameter(description = "User ID", required = true)
            @PathVariable Long userId) {
        return ResponseEntity.ok(teamService.getTeamByUser(userId));
    }

    @Operation(
        summary = "Get all members",
        description = "Get all team members across all startups"
    )
    @ApiResponse(responseCode = "200",
        description = "✅ List of all members")
    @GetMapping
    public ResponseEntity<List<TeamResponse>> getAllMembers() {
        return ResponseEntity.ok(teamService.getAllMembers());
    }
}