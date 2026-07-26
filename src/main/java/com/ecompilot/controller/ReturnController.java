package com.ecompilot.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/returns")
@CrossOrigin(origins = "*")
public class ReturnController {

    @GetMapping("/pending")
    public ResponseEntity<?> listPendingReturns() {
        return ResponseEntity.ok(Map.of("success", true, "data", List.of()));
    }

    @PostMapping("/scan")
    public ResponseEntity<?> processScan(@RequestBody Map<String, String> body) {
        // Mocked response for UI development
        return ResponseEntity.ok(Map.of(
            "success", true,
            "orderId", 1039,
            "clientName", "Fatima Z.",
            "product", "Sneakers (Red/38)",
            "status", "in_return"
        ));
    }

    @PostMapping("/resolve")
    public ResponseEntity<?> resolveReturn(@RequestBody Map<String, Object> data) {
        // resolution: RESTOCK, DAMAGE, LOST
        return ResponseEntity.ok(Map.of("success", true, "message", "Return resolved and inventory updated"));
    }

    @GetMapping("/history")
    public ResponseEntity<?> getReturnHistory() {
        return ResponseEntity.ok(Map.of("success", true, "data", List.of()));
    }
}
