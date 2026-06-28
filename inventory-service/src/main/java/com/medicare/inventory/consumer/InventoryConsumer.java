package com.medicare.inventory.consumer;

import com.medicare.inventory.dto.OrderItemDto;
import com.medicare.inventory.dto.OrderPlacedEvent;
import com.medicare.inventory.service.InventoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class InventoryConsumer {

    @Autowired
    private InventoryService inventoryService;

    @KafkaListener(topics = "order-placed-topic", groupId = "inventory-group")
    public void consumeOrderPlacedEvent(OrderPlacedEvent event) {
        System.out.println("Consuming order placed event for Order ID: " + event.getOrderId());
        try {
            for (OrderItemDto item : event.getItems()) {
                inventoryService.reserveStock(item.getMedicineId(), item.getQuantity(), event.getOrderId());
            }
            System.out.println("Stock reserved successfully for Order ID: " + event.getOrderId());
        } catch (Exception e) {
            System.err.println("Failed to reserve stock for Order ID: " + event.getOrderId() + ". Error: " + e.getMessage());
            // In a production app, we would publish an order-compensation/cancellation event here
        }
    }
}
