package com.ecompilot.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/finance")
@CrossOrigin(origins = "*")
public class FinanceController {

    @GetMapping("/summary")
    public ResponseEntity<?> getFinancialSummary(@RequestParam(required = false) String period) {
        // Mocked response for UI development
        return ResponseEntity.ok(Map.of(
            "success", true,
            "data", Map.of(
                "totalRevenue", 1250000.0,
                "netProfit", 450000.0,
                "adSpend", 300000.0,
                "shippingCosts", 250000.0,
                "cogs", 250000.0,
                "roi", 1.5
            )
        ));
    }

    @GetMapping("/wallets")
    public ResponseEntity<?> getWallets() {
        return ResponseEntity.ok(Map.of(
            "success", true,
            "data", List.of(
                Map.of("id", 1, "partner", "Yalidine", "currentBalance", 12500.0, "pendingBalance", 45000.0),
                Map.of("id", 2, "partner", "Noest", "currentBalance", 0.0, "pendingBalance", 12000.0),
                Map.of("id", 3, "partner", "Internal", "currentBalance", 250000.0, "pendingBalance", 0.0)
            )
        ));
    }

    @GetMapping("/transactions")
    public ResponseEntity<?> listTransactions() {
        return ResponseEntity.ok(Map.of("success", true, "data", List.of()));
    }

    @PostMapping("/transactions")
    public ResponseEntity<?> createTransaction(@RequestBody Map<String, Object> data) {
        return ResponseEntity.ok(Map.of("success", true));
    }
}
