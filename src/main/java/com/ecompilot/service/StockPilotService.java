package com.ecompilot.service;

import com.ecompilot.entity.*;
import com.ecompilot.repository.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Slf4j
@Service
public class StockPilotService {

    private final StockSyncConfigRepository configRepository;
    private final ProductMappingRepository mappingRepository;
    private final StockSyncEventRepository eventRepository;
    private final StockDeductionService stockDeductionService;
    private final RestTemplate restTemplate;

    public StockPilotService(StockSyncConfigRepository configRepository,
                             ProductMappingRepository mappingRepository,
                             StockSyncEventRepository eventRepository,
                             StockDeductionService stockDeductionService) {
        this.configRepository = configRepository;
        this.mappingRepository = mappingRepository;
        this.eventRepository = eventRepository;
        this.stockDeductionService = stockDeductionService;
        this.restTemplate = new RestTemplate();
    }

    @Async
    public void onStockMovement(StockMovement movement) {
        try {
            Long merchantId = movement.getMerchant().getId();
            List<StockSyncConfig> configs = configRepository.findByMerchantIdAndIsActiveTrue(merchantId);

            if (configs.isEmpty()) {
                return; // No active sync configured
            }

            Product product = movement.getProduct();
            ProductVariant variant = movement.getVariant();
            String sku = (variant != null) ? variant.getSku() : product.getSku();
            int totalAvailable = stockDeductionService.getAvailableStock(product, variant, movement.getWarehouse());

            for (StockSyncConfig config : configs) {
                syncStockToChannel(config, sku, totalAvailable, movement.getReferenceType());
            }
        } catch (Exception e) {
            log.error("Failed to process stock movement for sync: {}", e.getMessage());
        }
    }

    private void syncStockToChannel(StockSyncConfig config, String sku, int quantity, String triggerEvent) {
        Optional<ProductMapping> mappingOpt = mappingRepository.findBySkuAndConfigId(sku, config.getId());
        if (mappingOpt.isEmpty()) {
            return; // Product not mapped for this channel
        }

        ProductMapping mapping = mappingOpt.get();
        StockSyncEvent event = StockSyncEvent.builder()
                .config(config)
                .sku(sku)
                .status("PENDING")
                .triggerEvent(triggerEvent)
                .quantityPushed(quantity)
                .build();
        
        event = eventRepository.save(event);

        try {
            if ("WOOCOMMERCE".equals(config.getChannel())) {
                syncToWooCommerce(config, mapping.getExternalId(), quantity, event);
            } else if ("SHOPIFY".equals(config.getChannel())) {
                // Parse locationId from encrypted credentials (simplification for this example)
                String locationId = extractLocationId(config.getEncryptedCredentials());
                syncToShopify(config, mapping.getExternalId(), locationId, quantity, event);
            }
            
            event.setStatus("SUCCESS");
        } catch (Exception e) {
            event.setStatus("FAILED");
            event.setErrorMessage(e.getMessage());
            log.error("Sync failed for SKU {}: {}", sku, e.getMessage());
        }

        eventRepository.save(event);
    }

    private void syncToWooCommerce(StockSyncConfig config, String externalId, int quantity, StockSyncEvent event) {
        String url = config.getStoreUrl() + "/wp-json/wc/v3/products/" + externalId; // Could be variation endpoint
        
        // Simplification: In reality we would decrypt the credentials
        String credentials = extractCredentials(config.getEncryptedCredentials(), "consumerKey", "consumerSecret");
        String plainCreds = credentials; // e.g. "ck_123:cs_123"
        String base64Creds = Base64.getEncoder().encodeToString(plainCreds.getBytes());

        HttpHeaders headers = new HttpHeaders();
        headers.add("Authorization", "Basic " + base64Creds);
        headers.setContentType(MediaType.APPLICATION_JSON);

        String payload = String.format("{\"manage_stock\": true, \"stock_quantity\": %d}", quantity);
        event.setRequestPayload(payload);

        HttpEntity<String> request = new HttpEntity<>(payload, headers);
        ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.PUT, request, String.class);

        if (!response.getStatusCode().is2xxSuccessful()) {
            throw new RuntimeException("WooCommerce API returned " + response.getStatusCode());
        }
    }

    private void syncToShopify(StockSyncConfig config, String inventoryItemId, String locationId, int quantity, StockSyncEvent event) {
        String url = config.getStoreUrl() + "/admin/api/2023-10/inventory_levels/set.json";
        
        String accessToken = extractCredentials(config.getEncryptedCredentials(), "accessToken", "");

        HttpHeaders headers = new HttpHeaders();
        headers.add("X-Shopify-Access-Token", accessToken);
        headers.setContentType(MediaType.APPLICATION_JSON);

        String payload = String.format("{\"location_id\": %s, \"inventory_item_id\": %s, \"available\": %d}", 
                                        locationId, inventoryItemId, quantity);
        event.setRequestPayload(payload);

        HttpEntity<String> request = new HttpEntity<>(payload, headers);
        ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, request, String.class);

        if (!response.getStatusCode().is2xxSuccessful()) {
            throw new RuntimeException("Shopify API returned " + response.getStatusCode());
        }
    }

    // Mock extraction logic for the sake of the implementation
    private String extractCredentials(String json, String key1, String key2) {
        // In a real app, this would decrypt `config.getEncryptedCredentials()`
        // and parse JSON. Return mock string.
        return "mock_key:mock_secret"; 
    }

    private String extractLocationId(String json) {
        return "123456789"; 
    }

    @Scheduled(fixedDelay = 300000) // Every 5 minutes
    public void retryFailedSyncs() {
        log.info("Running retry task for failed StockPilot events...");
        
        int maxRetries = 3;
        LocalDateTime beforeTime = LocalDateTime.now().minusMinutes(5); // Wait at least 5 mins before first retry
        
        List<StockSyncEvent> failedEvents = eventRepository.findFailedEventsEligibleForRetry(maxRetries, beforeTime);
        
        for (StockSyncEvent event : failedEvents) {
            // Exponential backoff logic based on retry count
            int retryDelayMinutes = (int) Math.pow(5, event.getRetryCount() + 1); // 5m, 25m, 125m
            if (event.getCreatedAt().plusMinutes(retryDelayMinutes).isAfter(LocalDateTime.now())) {
                continue; // Not ready for retry yet
            }

            log.info("Retrying event {} (Retry {}/{})", event.getId(), event.getRetryCount() + 1, maxRetries);
            
            event.setRetryCount(event.getRetryCount() + 1);
            try {
                if ("WOOCOMMERCE".equals(event.getConfig().getChannel())) {
                    syncToWooCommerce(event.getConfig(), extractExternalId(event.getSku(), event.getConfig().getId()), event.getQuantityPushed(), event);
                } else if ("SHOPIFY".equals(event.getConfig().getChannel())) {
                    syncToShopify(event.getConfig(), extractExternalId(event.getSku(), event.getConfig().getId()), extractLocationId(event.getConfig().getEncryptedCredentials()), event.getQuantityPushed(), event);
                }
                event.setStatus("SUCCESS");
            } catch (Exception e) {
                event.setStatus("FAILED");
                event.setErrorMessage(e.getMessage());
            }
            eventRepository.save(event);
        }
    }

    private String extractExternalId(String sku, Long configId) {
        return mappingRepository.findBySkuAndConfigId(sku, configId)
                .map(ProductMapping::getExternalId)
                .orElseThrow(() -> new RuntimeException("Mapping not found during retry"));
    }
}
