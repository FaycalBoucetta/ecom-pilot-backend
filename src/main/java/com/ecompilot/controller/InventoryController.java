package com.ecompilot.controller;

import com.ecompilot.repository.StockMovementRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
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

    public InventoryController(
            StockMovementRepository stockMovementRepository,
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

        List<Map<String, Object>> result = new ArrayList<>();

        for (com.ecompilot.entity.Product p : products) {

            if ("SIMPLE".equals(p.getProductType())) {

                for (com.ecompilot.entity.Warehouse w : warehouses) {

                    int available = stockDeductionService.getAvailableStock(p, null, w);

                    if (available != 0 || w.getIsDefault()) {

                        Map<String, Object> item = new HashMap<>();

                        item.put("id", p.getId() + "-" + w.getId());
                        item.put("productId", p.getId());
                        item.put("productName", p.getName());
                        item.put("sku", p.getSku() != null ? p.getSku() : "N/A");
                        item.put("variantLabel", "");
                        item.put("warehouseName", w.getName());
                        item.put("available", available);
                        item.put("reserved", 0);
                        item.put("total", available);
                        item.put("status",
                                available > p.getLowStockThreshold()
                                        ? "In Stock"
                                        : (available > 0 ? "Low Stock" : "Out of Stock"));

                        result.add(item);
                    }
                }

            } else {

                List<com.ecompilot.entity.ProductVariant> variants =
                        productVariantRepository.findByProductId(p.getId());

                for (com.ecompilot.entity.ProductVariant v : variants) {

                    for (com.ecompilot.entity.Warehouse w : warehouses) {

                        int available = stockDeductionService.getAvailableStock(p, v, w);

                        if (available != 0 || w.getIsDefault()) {

                            Map<String, Object> item = new HashMap<>();

                            item.put("id", "v" + v.getId() + "-" + w.getId());
                            item.put("productId", p.getId());
                            item.put("variantId", v.getId());
                            item.put("productName", p.getName());
                            item.put("sku", v.getSku());
                            item.put("variantLabel", v.getVariantLabel());
                            item.put("warehouseName", w.getName());
                            item.put("available", available);
                            item.put("reserved", 0);
                            item.put("total", available);
                            item.put("status",
                                    available > v.getLowStockThreshold()
                                            ? "In Stock"
                                            : (available > 0 ? "Low Stock" : "Out of Stock"));

                            result.add(item);
                        }
                    }
                }
            }
        }

        return ResponseEntity.ok(Map.of(
                "success", true,
                "data", result
        ));
    }

    @PostMapping("/adjust")
    public ResponseEntity<?> adjustStock(@RequestBody Map<String, Object> adjustment) {

        return ResponseEntity.ok(Map.of(
                "success", true
        ));
    }
}