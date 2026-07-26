package com.ecompilot.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {
    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    public void notifyAgentNewOrderAssigned(Long agentId, Long orderId, String clientName, String wilaya) {
        log.info("Mock WebSocket push: [NEW_ORDER_ASSIGNED] agentId={} orderId={} clientName={} wilaya={}",
                agentId, orderId, clientName, wilaya);
    }

    public void notifyLowStock(Long merchantId, String productName, String variantLabel, int currentStock, int threshold) {
        log.info("Mock WebSocket push: [LOW_STOCK_ALERT] merchantId={} product={} variant={} stock={} threshold={}",
                merchantId, productName, variantLabel, currentStock, threshold);
        // Real implementation: push to "/topic/merchant/" + merchantId + "/alerts"
    }

    public void notifyOrderLabelGenerated(Long merchantId, Long orderId, String trackingCode) {
        log.info("Mock WebSocket push: [LABEL_SUCCESS] merchantId={} orderId={} trackingCode={}",
                merchantId, orderId, trackingCode);
    }

    public void notifyOrderLabelFailed(Long merchantId, Long orderId, String error) {
        log.info("Mock WebSocket push: [LABEL_FAILED] merchantId={} orderId={} error={}",
                merchantId, orderId, error);
    }
}
