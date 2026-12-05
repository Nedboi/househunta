package com.househunt.controller;

import com.househunt.dto.response.ApiResponse;
import com.househunt.model.entity.Agent;
import com.househunt.model.entity.PropertyAgent;
import com.househunt.service.AgentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/agents")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Agent Management", description = "APIs for managing agents and property assignments")
public class AgentController {

    private final AgentService agentService;

    /**
     * Register a new agent profile
     */
    @PostMapping("/register")
    @Operation(summary = "Register agent profile", description = "Create agent profile for user with AGENT role")
    public ResponseEntity<ApiResponse<Agent>> registerAgent(
            @RequestParam Long userId,
            @RequestParam String firstName,
            @RequestParam String lastName,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String companyName,
            @RequestParam(required = false) String licenseNumber,
            @RequestParam(required = false) String bio) {

        try {
            Agent agent = agentService.registerAgent(userId, firstName, lastName, phone,
                    companyName, licenseNumber, bio);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Agent registered successfully", agent));
        } catch (Exception e) {
            log.error("Failed to register agent: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(400, e.getMessage()));
        }
    }

    /**
     * Get agent by ID
     */
    @GetMapping("/{agentId}")
    @Operation(summary = "Get agent by ID", description = "Retrieve agent details by agent ID")
    public ResponseEntity<ApiResponse<Agent>> getAgent(@PathVariable Long agentId) {
        try {
            Agent agent = agentService.getAgentById(agentId);
            return ResponseEntity.ok(ApiResponse.success("Agent retrieved successfully", agent));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(404, e.getMessage()));
        }
    }

    /**
     * Get agent by user ID
     */
    @GetMapping("/user/{userId}")
    @Operation(summary = "Get agent by user ID", description = "Retrieve agent details by user ID")
    public ResponseEntity<ApiResponse<Agent>> getAgentByUserId(@PathVariable Long userId) {
        try {
            Agent agent = agentService.getAgentByUserId(userId);
            return ResponseEntity.ok(ApiResponse.success("Agent retrieved successfully", agent));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(404, e.getMessage()));
        }
    }

    /**
     * Get all active agents
     */
    @GetMapping
    @Operation(summary = "Get all active agents", description = "Retrieve list of all active agents")
    public ResponseEntity<ApiResponse<List<Agent>>> getAllActiveAgents() {
        List<Agent> agents = agentService.getAllActiveAgents();
        return ResponseEntity.ok(ApiResponse.success("Agents retrieved successfully", agents));
    }

    /**
     * Get available agents (not at max capacity)
     */
    @GetMapping("/available")
    @Operation(summary = "Get available agents", description = "Retrieve agents with available property slots")
    public ResponseEntity<ApiResponse<List<Agent>>> getAvailableAgents() {
        List<Agent> agents = agentService.getAvailableAgents();
        return ResponseEntity.ok(ApiResponse.success("Available agents retrieved successfully", agents));
    }

    /**
     * Assign agent to property
     */
    @PostMapping("/assign")
    @Operation(summary = "Assign agent to property", description = "Assign an agent to manage a property")
    public ResponseEntity<ApiResponse<PropertyAgent>> assignAgentToProperty(
            @RequestParam Long propertyId,
            @RequestParam Long agentId,
            @RequestParam Long assignedByUserId) {

        try {
            PropertyAgent assignment = agentService.assignAgentToProperty(propertyId, agentId, assignedByUserId);
            return ResponseEntity.ok(ApiResponse.success("Agent assigned to property successfully", assignment));
        } catch (Exception e) {
            log.error("Failed to assign agent to property: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(400, e.getMessage()));
        }
    }

    /**
     * Unassign agent from property
     */
    @DeleteMapping("/unassign/{propertyId}")
    @Operation(summary = "Unassign agent from property", description = "Remove agent assignment from a property")
    public ResponseEntity<ApiResponse<Void>> unassignAgentFromProperty(
            @PathVariable Long propertyId,
            @RequestParam Long unassignedByUserId) {

        try {
            agentService.unassignAgentFromProperty(propertyId, unassignedByUserId);
            return ResponseEntity.ok(ApiResponse.success("Agent unassigned from property successfully", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(400, e.getMessage()));
        }
    }

    /**
     * Get agent's assigned properties
     */
    @GetMapping("/{agentId}/properties")
    @Operation(summary = "Get agent properties", description = "Retrieve all properties assigned to an agent")
    public ResponseEntity<ApiResponse<List<PropertyAgent>>> getAgentProperties(@PathVariable Long agentId) {
        try {
            List<PropertyAgent> properties = agentService.getAgentProperties(agentId);
            return ResponseEntity.ok(ApiResponse.success("Agent properties retrieved successfully", properties));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(400, e.getMessage()));
        }
    }

    /**
     * Get agent's property count
     */
    @GetMapping("/{agentId}/property-count")
    @Operation(summary = "Get agent property count", description = "Get number of properties assigned to an agent")
    public ResponseEntity<ApiResponse<Map<String, Long>>> getAgentPropertyCount(@PathVariable Long agentId) {
        try {
            long count = agentService.getAgentPropertyCount(agentId);
            return ResponseEntity.ok(ApiResponse.success("Agent property count retrieved successfully",
                    Map.of("propertyCount", count)));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(400, e.getMessage()));
        }
    }

    /**
     * Update agent profile
     */
    @PutMapping("/{agentId}")
    @Operation(summary = "Update agent profile", description = "Update agent profile information")
    public ResponseEntity<ApiResponse<Agent>> updateAgentProfile(
            @PathVariable Long agentId,
            @RequestParam(required = false) String firstName,
            @RequestParam(required = false) String lastName,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String companyName,
            @RequestParam(required = false) String bio) {

        try {
            Agent agent = agentService.updateAgentProfile(agentId, firstName, lastName, phone, companyName, bio);
            return ResponseEntity.ok(ApiResponse.success("Agent profile updated successfully", agent));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(400, e.getMessage()));
        }
    }

    /**
     * Verify agent (admin only)
     */
    @PutMapping("/{agentId}/verify")
    @Operation(summary = "Verify agent", description = "Mark agent as verified (admin only)")
    public ResponseEntity<ApiResponse<Agent>> verifyAgent(@PathVariable Long agentId) {
        try {
            Agent agent = agentService.verifyAgent(agentId);
            return ResponseEntity.ok(ApiResponse.success("Agent verified successfully", agent));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(400, e.getMessage()));
        }
    }

    /**
     * Deactivate agent (admin only)
     */
    @PutMapping("/{agentId}/deactivate")
    @Operation(summary = "Deactivate agent", description = "Deactivate agent account (admin only)")
    public ResponseEntity<ApiResponse<Void>> deactivateAgent(@PathVariable Long agentId) {
        try {
            agentService.deactivateAgent(agentId);
            return ResponseEntity.ok(ApiResponse.success("Agent deactivated successfully", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(400, e.getMessage()));
        }
    }
}