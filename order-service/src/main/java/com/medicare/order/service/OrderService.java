package com.medicare.order.service;

import com.medicare.order.client.CartClient;
import com.medicare.order.dto.*;
import com.medicare.order.entity.Order;
import com.medicare.order.entity.OrderItem;
import com.medicare.order.repository.OrderItemRepository;
import com.medicare.order.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private CartClient cartClient;

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    @Transactional
    public OrderResponse checkout(Long customerId, OrderRequest request) {
        // Fetch cart via Feign
        CartDto cart = cartClient.getCart(customerId).getBody();
        if (cart == null || cart.getItems().isEmpty()) {
            throw new RuntimeException("Cannot checkout: Shopping cart is empty!");
        }

        // Check if prescription required but not provided
        String orderStatus = "PLACED";
        if (cart.isPrescriptionRequired()) {
            if (request.getPrescriptionId() == null) {
                orderStatus = "PENDING_PRESCRIPTION";
            } else {
                orderStatus = "PENDING_PRESCRIPTION"; // Stays pending until pharmacist validates in prescription-service
            }
        }

        Order order = Order.builder()
                .customerId(customerId)
                .prescriptionId(request.getPrescriptionId())
                .totalAmount(cart.getTotalAmount())
                .status(orderStatus)
                .paymentStatus("PENDING")
                .shippingAddress(request.getShippingAddress())
                .build();

        final Order savedOrder = orderRepository.save(order);

        List<OrderItem> orderItems = cart.getItems().stream()
                .map(item -> OrderItem.builder()
                        .order(savedOrder)
                        .medicineId(item.getMedicineId())
                        .quantity(item.getQuantity())
                        .price(item.getPrice())
                        .build())
                .collect(Collectors.toList());

        orderItemRepository.saveAll(orderItems);
        savedOrder.setItems(orderItems);

        // Clear cart downstream via Feign
        cartClient.clearCart(customerId);

        // If no prescription required, publish Order Placed event to Kafka for stock reservation
        if ("PLACED".equals(orderStatus)) {
            publishOrderPlacedEvent(savedOrder);
        }

        return convertToResponse(savedOrder);
    }

    @Transactional
    public void handlePrescriptionVerification(Long prescriptionId, String status) {
        orderRepository.findByPrescriptionId(prescriptionId).ifPresent(order -> {
            if ("VERIFIED".equalsIgnoreCase(status)) {
                order.setStatus("PLACED");
                orderRepository.save(order);
                publishOrderPlacedEvent(order);
                System.out.println("Rx verified. Order ID " + order.getId() + " status updated to PLACED.");
            } else if ("REJECTED".equalsIgnoreCase(status)) {
                order.setStatus("CANCELLED");
                orderRepository.save(order);
                System.out.println("Rx rejected. Order ID " + order.getId() + " status updated to CANCELLED.");
            }
        });
    }

    @Transactional
    public OrderResponse approveOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        if (!"PLACED".equals(order.getStatus())) {
            throw new RuntimeException("Order cannot be approved in current state: " + order.getStatus());
        }
        order.setStatus("APPROVED");
        return convertToResponse(orderRepository.save(order));
    }

    @Transactional
    public OrderResponse assignDeliveryPartner(Long orderId, Long partnerId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        order.setDeliveryPartnerId(partnerId);
        order.setStatus("SHIPPED");
        return convertToResponse(orderRepository.save(order));
    }

    @Transactional
    public OrderResponse updateDeliveryStatus(Long orderId, String status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        order.setStatus(status.toUpperCase());
        return convertToResponse(orderRepository.save(order));
    }

    public List<OrderResponse> getOrdersByCustomer(Long customerId) {
        return orderRepository.findByCustomerId(customerId).stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    public List<OrderResponse> getPendingApprovals() {
        return orderRepository.findByStatus("PLACED").stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    public List<OrderResponse> getAssignedOrders(Long partnerId) {
        return orderRepository.findByDeliveryPartnerId(partnerId).stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    public OrderResponse getOrderById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        return convertToResponse(order);
    }

    private void publishOrderPlacedEvent(Order order) {
        List<OrderItemEvent> eventItems = order.getItems().stream()
                .map(item -> OrderItemEvent.builder()
                        .medicineId(item.getMedicineId())
                        .quantity(item.getQuantity())
                        .build())
                .collect(Collectors.toList());

        OrderPlacedEvent event = OrderPlacedEvent.builder()
                .orderId(order.getId())
                .customerId(order.getCustomerId())
                .totalAmount(order.getTotalAmount())
                .items(eventItems)
                .shippingAddress(order.getShippingAddress())
                .build();

        kafkaTemplate.send("order-placed-topic", String.valueOf(order.getId()), event);
        System.out.println("Published order-placed event to Kafka for Order ID: " + order.getId());
    }

    private OrderResponse convertToResponse(Order order) {
        List<OrderItemResponse> itemResponses = order.getItems() != null ? order.getItems().stream()
                .map(item -> OrderItemResponse.builder()
                        .id(item.getId())
                        .medicineId(item.getMedicineId())
                        .quantity(item.getQuantity())
                        .price(item.getPrice())
                        .build())
                .collect(Collectors.toList()) : new ArrayList<>();

        return OrderResponse.builder()
                .id(order.getId())
                .customerId(order.getCustomerId())
                .prescriptionId(order.getPrescriptionId())
                .totalAmount(order.getTotalAmount())
                .status(order.getStatus())
                .paymentStatus(order.getPaymentStatus())
                .shippingAddress(order.getShippingAddress())
                .deliveryPartnerId(order.getDeliveryPartnerId())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .items(itemResponses)
                .build();
    }
}
