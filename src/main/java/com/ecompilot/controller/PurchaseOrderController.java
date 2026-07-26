package com.ecompilot.controller;

import com.ecompilot.entity.PurchaseOrder;
import com.ecompilot.entity.PurchaseOrderLine;
import com.ecompilot.entity.Warehouse;
import com.ecompilot.repository.PurchaseOrderRepository;
import com.ecompilot.repository.WarehouseRepository;
import com.ecompilot.service.StockDeductionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/purchase-orders")
@CrossOrigin(origins = "*")
public class PurchaseOrderController {

    private final PurchaseOrderRepository purchaseOrderRepository;
    private final StockDeductionService stockDeductionService;
    private final WarehouseRepository warehouseRepository;

    public PurchaseOrderController(PurchaseOrderRepository purchaseOrderRepository,
                                   StockDeductionService stockDeductionService,
                                   WarehouseRepository warehouseRepository) {
        this.purchaseOrderRepository = purchaseOrderRepository;
        this.stockDeductionService = stockDeductionService;
        this.warehouseRepository = warehouseRepository;
    }

    @GetMapping
    public ResponseEntity<?> listPOs() {
        return ResponseEntity.ok(Map.of("success", true, "data", purchaseOrderRepository.findAll()));
    }

    @PostMapping("/{id}/receive")
    @Transactional
    public ResponseEntity<?> receivePO(@PathVariable Long id, @RequestParam Long warehouseId, @RequestParam String userId) {
        PurchaseOrder po = purchaseOrderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("PO not found"));
        
        if ("RECEIVED".equals(po.getStatus())) {
            throw new RuntimeException("PO already received");
        }

        Warehouse warehouse = warehouseRepository.findById(warehouseId)
                .orElseThrow(() -> new RuntimeException("Warehouse not found"));

        po.setStatus("RECEIVED");
        purchaseOrderRepository.save(po);

        for (PurchaseOrderLine line : po.getLines()) {
            stockDeductionService.addStockMovement(
                    po.getMerchant(),
                    line.getProduct(),
                    line.getVariant(),
                    warehouse,
                    line.getQuantity(),
                    "stock-in",
                    "PURCHASE_ORDER",
                    po.getId(),
                    userId,
                    "PO Received"
            );
        }

        return ResponseEntity.ok(Map.of("success", true));
    }
}
