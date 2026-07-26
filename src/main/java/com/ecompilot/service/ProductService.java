package com.ecompilot.service;

import com.ecompilot.entity.Product;
import com.ecompilot.entity.ProductVariant;
import com.ecompilot.repository.ProductRepository;
import com.ecompilot.repository.ProductVariantRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductVariantRepository productVariantRepository;
    private final com.ecompilot.repository.WarehouseRepository warehouseRepository;
    private final com.ecompilot.repository.StockMovementRepository stockMovementRepository;

    public ProductService(ProductRepository productRepository, 
                          ProductVariantRepository productVariantRepository,
                          com.ecompilot.repository.WarehouseRepository warehouseRepository,
                          com.ecompilot.repository.StockMovementRepository stockMovementRepository) {
        this.productRepository = productRepository;
        this.productVariantRepository = productVariantRepository;
        this.warehouseRepository = warehouseRepository;
        this.stockMovementRepository = stockMovementRepository;
    }

    @Transactional
    public Product createProduct(Product product, List<Map<String, String>> variantsData) {
        product = productRepository.save(product);

        if ("VARIABLE".equals(product.getProductType()) && variantsData != null) {
            for (Map<String, String> variantMap : variantsData) {
                com.ecompilot.entity.ProductVariant variant = com.ecompilot.entity.ProductVariant.builder()
                        .product(product)
                        .sku(variantMap.get("sku"))
                        .variantLabel(variantMap.get("label"))
                        .attributeCombination(variantMap.get("attributes")) // This should be JSON string
                        .purchasePrice(variantMap.get("purchasePrice") != null ? new BigDecimal(variantMap.get("purchasePrice").toString()) : BigDecimal.ZERO)
                        .sellingPrice(variantMap.get("sellingPrice") != null ? new BigDecimal(variantMap.get("sellingPrice").toString()) : BigDecimal.ZERO)
                        .lowStockThreshold(variantMap.get("lowStockThreshold") != null ? Integer.parseInt(variantMap.get("lowStockThreshold").toString()) : 5)
                        .imageUrl(variantMap.get("imageUrl"))
                        .build();
                productVariantRepository.save(variant);
            }
        } else if ("SIMPLE".equals(product.getProductType())) {
            // Initialize stock for simple product if a default warehouse exists
            final Product finalProduct = product;
            warehouseRepository.findFirstByMerchantIdAndIsDefaultTrue(product.getMerchant().getId())
                .ifPresent(warehouse -> {
                    com.ecompilot.entity.StockMovement movement = com.ecompilot.entity.StockMovement.builder()
                            .merchant(finalProduct.getMerchant())
                            .product(finalProduct)
                            .warehouse(warehouse)
                            .movementType("stock-in")
                            .quantity(0) // Initial stock is 0
                            .referenceType("MANUAL")
                            .notes("Initial product creation")
                            .build();
                    stockMovementRepository.save(movement);
                });
        }
        return product;
    }
}
