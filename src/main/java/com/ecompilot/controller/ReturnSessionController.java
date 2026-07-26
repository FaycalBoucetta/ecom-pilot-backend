package com.ecompilot.controller;

import com.ecompilot.entity.*;
import com.ecompilot.repository.*;
import com.ecompilot.service.StockDeductionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/return-sessions")
@CrossOrigin(origins = "*")
public class ReturnSessionController {

    private final ReturnsScanSessionRepository sessionRepository;
    private final ReturnsScanItemRepository itemRepository;
    private final OrderRepository orderRepository;
    private final StockDeductionService stockDeductionService;
    private final UserRepository userRepository;

    public ReturnSessionController(ReturnsScanSessionRepository sessionRepository,
                                   ReturnsScanItemRepository itemRepository,
                                   OrderRepository orderRepository,
                                   StockDeductionService stockDeductionService,
                                   UserRepository userRepository) {
        this.sessionRepository = sessionRepository;
        this.itemRepository = itemRepository;
        this.orderRepository = orderRepository;
        this.stockDeductionService = stockDeductionService;
        this.userRepository = userRepository;
    }

    @PostMapping
    public ResponseEntity<?> createSession(@RequestBody ReturnsScanSession session) {
        // In real app, load expected count from courier API
        session.setExpectedReturnCount(10); // Mock
        return ResponseEntity.ok(Map.of("success", true, "data", sessionRepository.save(session)));
    }

    @PostMapping("/{id}/scan")
    @Transactional
    public ResponseEntity<?> scanBarcode(@PathVariable Long id, @RequestParam String barcode) {
        ReturnsScanSession session = sessionRepository.findById(id).get();
        
        // Find order by tracking number (mocking tracking number as externalOrderId or just searching)
        // In this app, let's assume we match by externalOrderId or a dedicated field (not present yet, using ID for now)
        Optional<Order> orderOpt = orderRepository.findAll().stream()
                .filter(o -> barcode.equals(o.getExternalOrderId()))
                .findFirst();

        ReturnsScanItem item = ReturnsScanItem.builder()
                .session(session)
                .trackingBarcode(barcode)
                .matchedOrder(orderOpt.orElse(null))
                .scanState(orderOpt.isPresent() ? "scanned" : "unexpected")
                .build();
        
        return ResponseEntity.ok(Map.of("success", true, "data", itemRepository.save(item)));
    }

    @PostMapping("/{id}/validate")
    @Transactional
    public ResponseEntity<?> validateSession(@PathVariable Long id, @RequestParam String userId) {
        ReturnsScanSession session = sessionRepository.findById(id).get();
        User user = userRepository.findById(Long.valueOf(userId)).get();

        session.setStatus("validated");
        session.setValidatedBy(user);
        sessionRepository.save(session);

        List<ReturnsScanItem> items = itemRepository.findBySessionId(id);
        for (ReturnsScanItem item : items) {
            if (item.getMatchedOrder() != null && "pending".equals(item.getRestockStatus())) {
                Order order = item.getMatchedOrder();
                stockDeductionService.restockForOrder(order, userId);
                order.setSubStatus("returned");
                order.setOrderType("COMPLETED");
                orderRepository.save(order);
                
                item.setRestockStatus("restocked");
                itemRepository.save(item);
            }
        }

        return ResponseEntity.ok(Map.of("success", true));
    }
}
