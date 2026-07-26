package com.ecompilot.controller;

import com.ecompilot.repository.StockMovementRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/inventory")
@CrossOrigin(origins = "*")
public class InventoryController {

    private final StockMovementRepository stockMovementRepository;
    private final com.ecompilot.repository.ProductRepository productRepository;
    private final com.ecompilot.repository.ProductVariantRepository productVariantRepository;
    private final com.ecompilot.service.StockDeductionService stockDeductionService;
    private final com.ecompilot.repository.WarehouseRepository warehouseRepository;

    public InventoryController(StockMovementRepository stockMovementRepository,
                               com.ecompilot.repository.ProductRepository productRepository,
                               com.ecompilot.repository.ProductVariantRepository productVariantRepository,
                               com.ecompilot.service.StockDeductionService stockDeductionService,
                               com.ecompilot.repository.WarehouseRepository warehouseRepository) {
        this.stockMovementRepository = stockMovementRepository;
        this.productRepository = productRepository;
        this.productVariantRepository = productVariantRepository;
        this.stockDeductionService = stockDeductionService;
        this.warehouseRepository = warehouseRepository;
    }

    @GetMapping
    public ResponseEntity<?> getInventoryOverview() {
        List<com.ecompilot.entity.Product> products = productRepository.findAll();
        List<com.ecompilot.entity.Warehouse> warehouses = warehouseRepository.findAll();
        
        java.util.List<Map<String, Object>> result = new java.util.ArrayList<>();
        
        for (com.ecompilot.entity.Product p : products) {
            if ("SIMPLE".equals(p.getProductType())) {
                for (com.ecompilot.entity.Warehouse w : warehouses) {
                    int available = stockDeductionService.getAvailableStock(p, null, w);
                    // Only add if there is a record or for default warehouse
                    if (available != 0 || w.getIsDefault()) {
                        result.add(Map.of(
                            "id", p.getId() + "-" + w.getId(),
                            "productId", p.getId(),
                            "productName", p.getName(),
                            "sku", p.getSku() != null ? p.getSku() : "N/A",
                            "variantLabel", "",
                            "warehouseName", w.getName(),
                            "available", available,
                            "reserved", 0, // Placeholder
                            "total", available,
                            "status", available > p.getLowStockThreshold() ? "In Stock" : (available > 0 ? "Low Stock" : "Out of Stock")
                        ));
                    }
                }
            } else {
                List<com.ecompilot.entity.ProductVariant> variants = productVariantRepository.findByProductId(p.getId());
                for (com.ecompilot.entity.ProductVariant v : variants) {
                    for (com.ecompilot.entity.Warehouse w : warehouses) {
                        int available = stockDeductionService.getAvailableStock(p, v, w);
                        if (available != 0 || w.getIsDefault()) {
                            result.add(Map.of(
                                "id", "v" + v.getId() + "-" + w.getId(),
                                "productId", p.getId(),
                                "variantId", v.getId(),
                                "productName", p.getName(),
                                "sku", v.getSku(),
                                "variantLabel", v.getVariantLabel(),
                                "warehouseName", w.getName(),
                                "available", available,
                                "reserved", 0,
                                "total", available,
                                "status", available > v.getLowStockThreshold() ? "In Stock" : (available > 0 ? "Low Stock" : "Out of Stock")
                            ));
                        }
                    }
                }
            }
        }
        
        return ResponseEntity.ok(Map.of("success", true, "data", result)); 
    }

    @PostMapping("/adjust")
    public ResponseEntity<?> adjustStock(@RequestBody Map<String, Object> adjustment) {
        // Implementation for manual adjustment can go here
        return ResponseEntity.ok(Map.of("success", true));
    }
}
