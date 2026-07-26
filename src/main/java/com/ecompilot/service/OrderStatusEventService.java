package com.ecompilot.service;

import com.ecompilot.entity.Order;
import com.ecompilot.entity.OrderStatusEvent;
import com.ecompilot.repository.OrderStatusEventRepository;
import org.springframework.stereotype.Service;

@Service
public class OrderStatusEventService {

    private final OrderStatusEventRepository orderStatusEventRepository;

    public OrderStatusEventService(OrderStatusEventRepository orderStatusEventRepository) {
        this.orderStatusEventRepository = orderStatusEventRepository;
    }

    public void logEdit(Order order, String changedByUserId, String diffJson) {
        OrderStatusEvent event = OrderStatusEvent.builder()
            .order(order)
            .previousSubStatus(order.getSubStatus())
            .newSubStatus(order.getSubStatus())
            .previousOrderType(order.getOrderType())
            .newOrderType(order.getOrderType())
            .notes(diffJson)
            .changedByType("USER") 
            // changedByUser relies on User entity lookup, but we just use triggeredBy as context or skip if not implemented
            .build();
            
        orderStatusEventRepository.save(event);
    }
}
