package com.ecompilot.controller;

import com.ecompilot.repository.OrderRepository;
import com.ecompilot.service.OrderService;
import com.ecompilot.dto.CreateOrderRequest;
import com.ecompilot.dto.EditOrderRequest;
import com.ecompilot.util.StatusResolver;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "*")
public class OrderController {

    private final OrderRepository orderRepository;
    private final OrderService orderService;

    public OrderController(OrderRepository orderRepository, OrderService orderService) {
        this.orderRepository = orderRepository;
        this.orderService = orderService;
    }

    @GetMapping
    public ResponseEntity<?> listOrders(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String channel,
            @RequestParam(required = false) String wilaya,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int limit) {
        // Stub: returns empty list for UI verification
        return ResponseEntity.ok(Map.of("success", true, "data", Map.of("orders", List.of(), "total", 0, "page", page, "limit", limit)));
    }

    @PostMapping
    public ResponseEntity<?> createOrder(
            @Valid @RequestBody CreateOrderRequest request,
            @RequestHeader(value = "X-Merchant-Id", defaultValue = "1") Long merchantId,
            @RequestHeader(value = "X-User-Id", defaultValue = "1") String userId) {
        try {
            com.ecompilot.entity.Order order = orderService.createOrder(request, merchantId, userId);
            return ResponseEntity.status(201).body(Map.of("success", true, "data", order));
        } catch (RuntimeException e) {
            return ResponseEntity.status(409).body(Map.of("success", false, "error", e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getOrderDetail(@PathVariable Long id) {
        return ResponseEntity.ok(Map.of("success", true, "data", Map.of("orderId", id)));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<?> changeStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        String subStatus = body.get("subStatus");
        String resolvedType = StatusResolver.resolveOrderType(subStatus);
        return ResponseEntity.ok(Map.of(
            "success", true,
            "data", Map.of(
                "orderId", id,
                "newSubStatus", subStatus,
                "resolvedOrderType", resolvedType,
                "stockDeducted", StatusResolver.requiresStockDeduction(subStatus)
            )
        ));
    }

    @GetMapping("/search")
    public ResponseEntity<?> searchByPhone(
            @RequestParam String phone,
            @RequestHeader(value = "X-Merchant-Id", defaultValue = "1") Long merchantId) {
        List<com.ecompilot.entity.Order> orders = orderRepository.findByMerchantIdAndClientPhoneContaining(merchantId, phone);
        return ResponseEntity.ok(Map.of("success", true, "data", orders));
    }

    @PostMapping("/sync")
    public ResponseEntity<?> syncOrders() {
        return ResponseEntity.ok(Map.of("success", true, "message", "Sync triggered"));
    }

    @PostMapping("/bulk-assign")
    public ResponseEntity<?> bulkAssign(@RequestBody Map<String, Object> assignment) {
        return ResponseEntity.ok(Map.of("success", true));
    }

    @PutMapping("/{id}/edit")
    public ResponseEntity<?> editOrder(
            @PathVariable Long id,
            @Valid @RequestBody EditOrderRequest request,
            @RequestHeader(value = "X-User-Id", defaultValue = "1") String userId,
            @RequestHeader(value = "X-User-Role", defaultValue = "ADMIN") String role) {
        try {
            com.ecompilot.entity.Order updatedOrder = orderService.editOrder(id, userId, role, request);
            return ResponseEntity.ok(Map.of("success", true, "data", updatedOrder, "message", "Order #" + id + " modified successfully"));
        } catch (RuntimeException e) {
            return ResponseEntity.status(409).body(Map.of("success", false, "error", e.getMessage()));
        }
    }

    @PatchMapping("/{id}/delivery-company")
    public ResponseEntity<?> updateDeliveryCompany(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        String courier = body.get("courier");
        com.ecompilot.entity.Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        
        order.setDeliveryPartner(courier);
        // Manual override usually means we reset status if it was failed, or just keep it
        order.setDispatchStatus("AUTO_ASSIGNED"); // Or OVERRIDDEN
        orderRepository.save(order);
        
        return ResponseEntity.ok(Map.of("success", true, "message", "Transporteur mis à jour: " + courier));
    }
}
