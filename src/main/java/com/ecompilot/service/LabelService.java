package com.ecompilot.service;

import com.ecompilot.entity.Order;
import com.ecompilot.repository.OrderRepository;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Service
public class LabelService {

    private final OrderRepository orderRepository;
    private final NotificationService notificationService;

    public LabelService(OrderRepository orderRepository, NotificationService notificationService) {
        this.orderRepository = orderRepository;
        this.notificationService = notificationService;
    }

    @Async
    @Transactional
    public void generateLabelAsync(Long orderId) {
        try {
            // Simulate API delay
            Thread.sleep(3000);

            Order order = orderRepository.findById(orderId)
                    .orElseThrow(() -> new RuntimeException("Order not found"));

            // Simulate successful API call to courier
            String trackingCode = "TRK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            
            order.setTrackingCode(trackingCode);
            order.setSubStatus("out_for_delivery"); // Set to out for delivery as per requirement
            order.setDispatchStatus("AUTO_ASSIGNED");
            
            orderRepository.save(order);

            // Notify via WebSocket (notificationService handles this)
            notificationService.notifyOrderLabelGenerated(order.getMerchant().getId(), order.getId(), trackingCode);

        } catch (Exception e) {
            // Handle failure
            orderRepository.findById(orderId).ifPresent(order -> {
                order.setDispatchStatus("LABEL_FAILED");
                orderRepository.save(order);
                notificationService.notifyOrderLabelFailed(order.getMerchant().getId(), order.getId(), e.getMessage());
            });
        }
    }
}
