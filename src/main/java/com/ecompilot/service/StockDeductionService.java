package com.ecompilot.service;

import com.ecompilot.entity.*;
import com.ecompilot.repository.StockMovementRepository;
import com.ecompilot.repository.WarehouseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.context.annotation.Lazy;

import java.util.List;

@Service
public class StockDeductionService {

    private final StockMovementRepository stockMovementRepository;
    private final WarehouseRepository warehouseRepository;
    private final NotificationService notificationService;
    private final StockPilotService stockPilotService;

    public StockDeductionService(StockMovementRepository stockMovementRepository,
                                 WarehouseRepository warehouseRepository,
                                 NotificationService notificationService,
                                 @Lazy StockPilotService stockPilotService) {
        this.stockMovementRepository = stockMovementRepository;
        this.warehouseRepository = warehouseRepository;
        this.notificationService = notificationService;
        this.stockPilotService = stockPilotService;
    }

    public int getAvailableStock(Product product, ProductVariant variant, Warehouse warehouse) {
        if (warehouse == null) return 0;
        if (variant != null) {
            return stockMovementRepository.sumQuantityByVariantIdAndWarehouseId(variant.getId(), warehouse.getId());
        } else {
            return stockMovementRepository.sumQuantityByProductIdAndWarehouseId(product.getId(), warehouse.getId());
        }
    }

    @Transactional
    public void deductStockForOrder(Order order, String triggeredBy) {
        Warehouse warehouse = order.getWarehouse();
        if (warehouse == null) {
            warehouse = warehouseRepository.findFirstByMerchantIdAndIsDefaultTrue(order.getMerchant().getId())
                    .orElseThrow(() -> new RuntimeException("No default warehouse found for merchant"));
            order.setWarehouse(warehouse);
        }

        // Validate all items first
        for (OrderLineItem item : order.getLineItems()) {
            int available = getAvailableStock(item.getProduct(), item.getVariant(), warehouse);
            if (available < item.getQuantity()) {
                String label = item.getVariantLabelSnapshot() != null ? item.getVariantLabelSnapshot() : "";
                throw new RuntimeException("INSUFFICIENT_STOCK:" + item.getProductNameSnapshot() + " " + label);
            }
        }

        // Perform deduction
        for (OrderLineItem item : order.getLineItems()) {
            StockMovement movement = StockMovement.builder()
                    .merchant(order.getMerchant())
                    .product(item.getProduct())
                    .variant(item.getVariant())
                    .warehouse(warehouse)
                    .movementType("sale")
                    .quantity(-item.getQuantity())
                    .referenceType("ORDER")
                    .referenceId(order.getId())
                    .lineItemId(item.getId())
                    .triggeredBy(triggeredBy)
                    .notes("Order confirmed")
                    .build();
            stockMovementRepository.save(movement);
            stockPilotService.onStockMovement(movement);

            // Check low stock
            checkLowStockAlert(item.getProduct(), item.getVariant(), warehouse);
        }
    }

    @Transactional
    public void restockForOrder(Order order, String triggeredBy) {
        Warehouse warehouse = order.getWarehouse();
        if (warehouse == null) return;

        for (OrderLineItem item : order.getLineItems()) {
            StockMovement movement = StockMovement.builder()
                    .merchant(order.getMerchant())
                    .product(item.getProduct())
                    .variant(item.getVariant())
                    .warehouse(warehouse)
                    .movementType("return")
                    .quantity(item.getQuantity())
                    .referenceType("ORDER")
                    .referenceId(order.getId())
                    .lineItemId(item.getId())
                    .triggeredBy(triggeredBy)
                    .notes("Order returned")
                    .build();
            stockMovementRepository.save(movement);
            stockPilotService.onStockMovement(movement);
        }
    }

    @Transactional
    public void addStockMovement(Merchant merchant, Product product, ProductVariant variant, Warehouse warehouse, 
                                 int quantity, String type, String referenceType, Long referenceId, String triggeredBy, String notes) {
        StockMovement movement = StockMovement.builder()
                .merchant(merchant)
                .product(product)
                .variant(variant)
                .warehouse(warehouse)
                .movementType(type)
                .quantity(quantity)
                .referenceType(referenceType)
                .referenceId(referenceId)
                .triggeredBy(triggeredBy)
                .notes(notes)
                .build();
        stockMovementRepository.save(movement);
        stockPilotService.onStockMovement(movement);
        
        if (quantity < 0) {
            checkLowStockAlert(product, variant, warehouse);
        }
    }

    private void checkLowStockAlert(Product product, ProductVariant variant, Warehouse warehouse) {
        int available = getAvailableStock(product, variant, warehouse);
        int threshold = (variant != null) ? variant.getLowStockThreshold() : product.getLowStockThreshold();
        
        if (available <= threshold) {
            notificationService.notifyLowStock(
                    product.getMerchant().getId(), 
                    product.getName(), 
                    (variant != null ? variant.getVariantLabel() : null), 
                    available, 
                    threshold
            );
        }
    }
}
