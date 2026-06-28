package com.medicare.notification.consumer;

import com.medicare.notification.dto.OrderPlacedEvent;
import com.medicare.notification.dto.PrescriptionVerifiedEvent;
import com.medicare.notification.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class NotificationConsumer {

    @Autowired
    private NotificationService notificationService;

    @KafkaListener(topics = "order-placed-topic", groupId = "notification-group")
    public void consumeOrderPlacedEvent(OrderPlacedEvent event) {
        System.out.println("Notification Service: Consumed order-placed event for Order ID: " + event.getOrderId());
        String emailBody = String.format(
                "Hello Customer,\n\nYour order #%d has been successfully placed!\n" +
                "Total Amount: $%.2f\nShipping Address: %s\n\nThank you for choosing MediCare Pharmacy!",
                event.getOrderId(), event.getTotalAmount(), event.getShippingAddress()
        );
        notificationService.sendEmail("customer@medicare.com", "Order Placed - MediCare Pharmacy", emailBody);
    }

    @KafkaListener(topics = "prescription-verified-topic", groupId = "notification-group")
    public void consumePrescriptionVerifiedEvent(PrescriptionVerifiedEvent event) {
        System.out.println("Notification Service: Consumed prescription-verified event for Rx ID: " + event.getPrescriptionId());
        String emailBody = String.format(
                "Hello Customer,\n\nYour uploaded Prescription (ID: #%d) status has been updated.\n" +
                "Status: %s\nRemarks: %s\n\nThank you!",
                event.getPrescriptionId(), event.getStatus(), event.getRemarks()
        );
        notificationService.sendEmail("customer@medicare.com", "Prescription Review Result - MediCare Pharmacy", emailBody);
    }
}
