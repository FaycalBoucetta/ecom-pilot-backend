package com.ecompilot.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/integrations")
@CrossOrigin(origins = "*")
public class IntegrationController {

    private final com.ecompilot.repository.MerchantRepository merchantRepository;

    public IntegrationController(com.ecompilot.repository.MerchantRepository merchantRepository) {
        this.merchantRepository = merchantRepository;
    }

    @GetMapping("/channels")
    public ResponseEntity<?> listChannels() {
        return ResponseEntity.ok(Map.of("success", true, "data", List.of()));
    }

    @PostMapping("/channels")
    public ResponseEntity<?> connectChannel(@RequestBody Map<String, Object> data) {
        return ResponseEntity.ok(Map.of("success", true, "message", "Channel connected"));
    }

    @DeleteMapping("/channels/{id}")
    public ResponseEntity<?> disconnectChannel(@PathVariable Long id) {
        return ResponseEntity.ok(Map.of("success", true));
    }

    @GetMapping("/delivery")
    public ResponseEntity<?> listDeliveryPartners() {
        return ResponseEntity.ok(Map.of("success", true, "data", List.of()));
    }

    @PostMapping("/delivery")
    public ResponseEntity<?> connectDeliveryPartner(@RequestBody Map<String, Object> data) {
        return ResponseEntity.ok(Map.of("success", true, "message", "Delivery partner connected"));
    }

    @PatchMapping("/delivery-mode")
    public ResponseEntity<?> updateDeliveryMode(
            @RequestBody Map<String, String> body,
            @RequestHeader(value = "X-Merchant-Id", defaultValue = "1") Long merchantId) {
        String mode = body.get("mode");
        com.ecompilot.entity.Merchant merchant = merchantRepository.findById(merchantId)
                .orElseThrow(() -> new RuntimeException("Merchant not found"));
        merchant.setDeliverySyncMode(mode);
        merchantRepository.save(merchant);
        return ResponseEntity.ok(Map.of("success", true, "message", "Mode mis à jour: " + mode));
    }
}
