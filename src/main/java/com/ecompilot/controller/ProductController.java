package com.ecompilot.controller;

import com.ecompilot.entity.Product;
import com.ecompilot.repository.ProductRepository;
import com.ecompilot.service.ProductService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "*")
public class ProductController {

    private final ProductRepository productRepository;
    private final ProductService productService;
    private final com.ecompilot.repository.MerchantRepository merchantRepository;
    private final com.ecompilot.repository.SupplierRepository supplierRepository;

    public ProductController(ProductRepository productRepository, 
                             ProductService productService,
                             com.ecompilot.repository.MerchantRepository merchantRepository,
                             com.ecompilot.repository.SupplierRepository supplierRepository) {
        this.productRepository = productRepository;
        this.productService = productService;
        this.merchantRepository = merchantRepository;
        this.supplierRepository = supplierRepository;
    }

    @GetMapping
    public ResponseEntity<?> listProducts() {
        List<Product> products = productRepository.findAll();
        return ResponseEntity.ok(Map.of("success", true, "data", products));
    }

    @PostMapping
    public ResponseEntity<?> createProduct(@RequestBody Map<String, Object> payload) {
        // Find default merchant for demo
        com.ecompilot.entity.Merchant merchant = merchantRepository.findAll().stream().findFirst().orElse(null);
        if (merchant == null) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "No merchant found"));
        }

        Product product = Product.builder()
                .merchant(merchant)
                .name((String) payload.get("name"))
                .productType((String) payload.get("productType"))
                .description((String) payload.get("description"))
                .imageUrl((String) payload.get("imageUrl"))
                .defaultCourier((String) payload.get("defaultCourier"))
                .build();

        if ("SIMPLE".equals(product.getProductType())) {
            product.setSku((String) payload.get("sku"));
            if (payload.get("purchasePrice") != null) {
                product.setPurchasePrice(new java.math.BigDecimal(payload.get("purchasePrice").toString()));
            }
            if (payload.get("sellingPrice") != null) {
                product.setSellingPrice(new java.math.BigDecimal(payload.get("sellingPrice").toString()));
            }
            product.setLowStockThreshold((Integer) payload.getOrDefault("lowStockThreshold", 5));
        }

        // Handle supplier
        if (payload.get("supplierId") != null && !payload.get("supplierId").toString().isEmpty()) {
            Long supplierId = Long.valueOf(payload.get("supplierId").toString());
            supplierRepository.findById(supplierId).ifPresent(product::setSupplier);
        }

        List<Map<String, String>> variantsData = (List<Map<String, String>>) payload.get("variants");
        
        Product savedProduct = productService.createProduct(product, variantsData);

        return ResponseEntity.ok(Map.of("success", true, "data", savedProduct));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteProduct(@PathVariable Long id) {
        productRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("success", true));
    }

    @PatchMapping("/bulk-courier")
    public ResponseEntity<?> bulkUpdateCourier(@RequestBody Map<String, Object> body) {
        List<Long> productIds = (List<Long>) body.get("productIds");
        String courier = (String) body.get("courier");
        
        List<Product> products = productRepository.findAllById(productIds);
        for (Product p : products) {
            p.setDefaultCourier(courier);
        }
        productRepository.saveAll(products);
        
        return ResponseEntity.ok(Map.of("success", true, "message", products.size() + " produits mis à jour."));
    }
}
