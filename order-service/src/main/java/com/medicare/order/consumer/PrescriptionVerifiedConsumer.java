package com.medicare.order.consumer;

import com.medicare.order.dto.PrescriptionVerifiedEvent;
import com.medicare.order.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class PrescriptionVerifiedConsumer {

    @Autowired
    private OrderService orderService;

    @KafkaListener(topics = "prescription-verified-topic", groupId = "order-group")
    public void consumePrescriptionVerifiedEvent(PrescriptionVerifiedEvent event) {
        System.out.println("Consuming prescription verified event for Rx ID: " + event.getPrescriptionId() + " with Status: " + event.getStatus());
        orderService.handlePrescriptionVerification(event.getPrescriptionId(), event.getStatus());
    }
}
