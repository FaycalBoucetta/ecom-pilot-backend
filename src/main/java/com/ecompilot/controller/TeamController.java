package com.ecompilot.controller;

import com.ecompilot.service.TeamService;
import com.ecompilot.entity.User;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/team")
public class TeamController {

    private final TeamService teamService;

    public TeamController(TeamService teamService) {
        this.teamService = teamService;
    }

    @GetMapping("/members")
    public ResponseEntity<?> listMembers(
            @RequestHeader(value = "X-Merchant-Id", defaultValue = "1") Long merchantId) {
        List<User> agents = teamService.listAgentsByMerchant(merchantId);
        return ResponseEntity.ok(Map.of("success", true, "data", agents));
    }

    @PostMapping("/agents")
    public ResponseEntity<?> createAgent(
            @RequestBody Map<String, Object> body,
            @RequestHeader(value = "X-Merchant-Id", defaultValue = "1") Long merchantId) {
        try {
            System.out.println(">>> CREATING AGENT: " + body);
            User agent = teamService.createAgent(
                    (String) body.get("fullName"),
                    (String) body.get("email"),
                    (String) body.get("password"),
                    (String) body.get("wilayas"),
                    merchantId
            );
            return ResponseEntity.status(201).body(Map.of("success", true, "data", agent));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(409).body(Map.of("success", false, "error", e.getMessage()));
        }
    }

    @DeleteMapping("/members/{id}")
    public ResponseEntity<?> deactivateMember(@PathVariable Long id) {
        teamService.deleteMember(id);
        return ResponseEntity.ok(Map.of("success", true, "message", "Member deactivated"));
    }

    @PutMapping("/members/{id}/shift")
    public ResponseEntity<?> updateShift(
            @PathVariable Long id,
            @RequestBody Map<String, Object> body) {
        List<Integer> days = (List<Integer>) body.get("days");
        LocalTime start = LocalTime.parse((String) body.get("startTime"));
        LocalTime end = LocalTime.parse((String) body.get("endTime"));
        
        teamService.updateAgentShifts(id, days, start, end);
        return ResponseEntity.ok(Map.of("success", true, "message", "Horaires mis à jour"));
    }

    @PatchMapping("/members/{id}/availability")
    public ResponseEntity<?> updateAvailability(@PathVariable Long id, @RequestBody Map<String, String> body) {
        teamService.updateAvailability(id, body.get("status"));
        return ResponseEntity.ok(Map.of("success", true));
    }

    @GetMapping("/check-email")
    public ResponseEntity<?> checkEmail(@RequestParam String email) {
        boolean taken = teamService.isEmailTaken(email);
        return ResponseEntity.ok(Map.of("success", true, "taken", taken));
    }

    @GetMapping("/coverage")
    public ResponseEntity<?> getCoverage() {
        // Placeholder for schedule grid data
        return ResponseEntity.ok(Map.of("success", true, "data", List.of()));
    }

    @PutMapping("/members/{id}/profit-rate")
    public ResponseEntity<?> setProfitRate(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        try {
            double rate = ((Number) body.get("profitPerDelivery")).doubleValue();
            teamService.setProfitRate(id, java.math.BigDecimal.valueOf(rate));
            return ResponseEntity.ok(Map.of("success", true, "message", "Taux mis à jour"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "error", e.getMessage()));
        }
    }

    @GetMapping("/members/{id}/profit-rate")
    public ResponseEntity<?> getProfitRate(@PathVariable Long id) {
        java.math.BigDecimal rate = teamService.getProfitRate(id);
        return ResponseEntity.ok(Map.of("success", true, "profitPerDelivery", rate));
    }

    @GetMapping("/members/me/stats")
    public ResponseEntity<?> getMyStats(
            @RequestParam(defaultValue = "ALL") String range,
            @org.springframework.security.core.annotation.AuthenticationPrincipal org.springframework.security.core.userdetails.UserDetails userDetails) {
        User currentUser = teamService.getUserByEmail(userDetails.getUsername());
        Map<String, Object> stats = teamService.getAgentStats(currentUser.getId(), range);
        return ResponseEntity.ok(Map.of("success", true, "data", stats));
    }

    @GetMapping("/members/me/orders")
    public ResponseEntity<?> getMyOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @org.springframework.security.core.annotation.AuthenticationPrincipal org.springframework.security.core.userdetails.UserDetails userDetails) {
        User currentUser = teamService.getUserByEmail(userDetails.getUsername());
        List<?> orders = teamService.getAgentRecentOrders(currentUser.getId(), page, size);
        return ResponseEntity.ok(Map.of("success", true, "data", orders));
    }

    @GetMapping("/members/me/earnings")
    public ResponseEntity<?> getMyEarnings(
            @RequestParam(defaultValue = "MONTH") String range,
            @org.springframework.security.core.annotation.AuthenticationPrincipal org.springframework.security.core.userdetails.UserDetails userDetails) {
        User currentUser = teamService.getUserByEmail(userDetails.getUsername());
        Map<String, Object> earnings = teamService.getAgentEarnings(currentUser.getId(), range);
        return ResponseEntity.ok(Map.of("success", true, "data", earnings));
    }
}
