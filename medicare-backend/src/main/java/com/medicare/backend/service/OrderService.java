package com.medicare.backend.service;

import com.medicare.backend.dto.*;
import com.medicare.backend.entity.Medicine;
import com.medicare.backend.entity.Order;
import com.medicare.backend.entity.OrderItem;
import com.medicare.backend.repository.MedicineRepository;
import com.medicare.backend.repository.OrderItemRepository;
import com.medicare.backend.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private CartService cartService;

    @Autowired
    private InventoryService inventoryService;

    @Autowired
    private MedicineRepository medicineRepository;

    @Transactional
    public OrderResponse checkout(Long customerId, OrderRequest request) {
        // Fetch cart directly in-process
        CartDto cart = cartService.getCart(customerId);
        if (cart == null || cart.getItems().isEmpty()) {
            throw new RuntimeException("Cannot checkout: Shopping cart is empty!");
        }

        // Check if prescription required but not provided
        String orderStatus = "PLACED";
        if (cart.isPrescriptionRequired()) {
            orderStatus = "PENDING_PRESCRIPTION";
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

        // Clear cart directly in-process
        cartService.clearCart(customerId);

        // If no prescription required, trigger stock reservation directly in-process
        if ("PLACED".equals(orderStatus)) {
            reserveInventoryStock(savedOrder);
        }

        // Simulated email notification log
        System.out.println("[SIMULATED EMAIL] Order ID " + savedOrder.getId() + " placed with status " + orderStatus);

        return convertToResponse(savedOrder);
    }

    @Transactional
    public void handlePrescriptionVerification(Long prescriptionId, String status) {
        orderRepository.findByPrescriptionId(prescriptionId).ifPresent(order -> {
            if ("VERIFIED".equalsIgnoreCase(status)) {
                order.setStatus("PLACED");
                orderRepository.save(order);
                reserveInventoryStock(order);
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
        Order savedOrder = orderRepository.save(order);

        // Simulated email notification log
        System.out.println("[SIMULATED EMAIL] Order ID " + order.getId() + " approved.");

        return convertToResponse(savedOrder);
    }

    @Transactional
    public OrderResponse assignDeliveryPartner(Long orderId, Long partnerId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        order.setDeliveryPartnerId(partnerId);
        order.setStatus("SHIPPED");
        Order savedOrder = orderRepository.save(order);

        // Simulated email notification log
        System.out.println("[SIMULATED EMAIL] Order ID " + order.getId() + " assigned to delivery partner ID " + partnerId);

        return convertToResponse(savedOrder);
    }

    @Transactional
    public OrderResponse updateDeliveryStatus(Long orderId, String status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        order.setStatus(status.toUpperCase());
        Order savedOrder = orderRepository.save(order);

        // Simulated email notification log
        System.out.println("[SIMULATED EMAIL] Order ID " + order.getId() + " delivery status updated to " + status);

        return convertToResponse(savedOrder);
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

    private void reserveInventoryStock(Order order) {
        for (OrderItem item : order.getItems()) {
            inventoryService.reserveStock(item.getMedicineId(), item.getQuantity(), order.getId());
        }
        System.out.println("Inventory reserved directly for Order ID: " + order.getId());
    }

    private OrderResponse convertToResponse(Order order) {
        List<OrderItemResponse> itemResponses = order.getItems() != null ? order.getItems().stream()
                .map(item -> {
                    Optional<Medicine> medOpt = medicineRepository.findById(item.getMedicineId());
                    String name = "Unknown Medicine";
                    String brand = "Unknown Brand";
                    if (medOpt.isPresent()) {
                        name = medOpt.get().getName();
                        brand = medOpt.get().getBrand();
                    }
                    return OrderItemResponse.builder()
                            .id(item.getId())
                            .medicineId(item.getMedicineId())
                            .medicineName(name)
                            .brand(brand)
                            .quantity(item.getQuantity())
                            .price(item.getPrice())
                            .build();
                })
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
