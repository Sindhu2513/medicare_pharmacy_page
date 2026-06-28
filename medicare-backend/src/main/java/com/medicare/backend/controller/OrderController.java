package com.medicare.backend.controller;

import com.medicare.backend.dto.OrderRequest;
import com.medicare.backend.dto.OrderResponse;
import com.medicare.backend.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @PostMapping("/checkout")
    public ResponseEntity<OrderResponse> checkout(@RequestHeader("X-User-Id") Long customerId,
                                                  @RequestBody OrderRequest request) {
        return ResponseEntity.ok(orderService.checkout(customerId, request));
    }

    @GetMapping("/customer")
    public ResponseEntity<List<OrderResponse>> getMyOrders(@RequestHeader("X-User-Id") Long customerId) {
        return ResponseEntity.ok(orderService.getOrdersByCustomer(customerId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getById(@PathVariable("id") Long id) {
        return ResponseEntity.ok(orderService.getOrderById(id));
    }

    @GetMapping("/pending-approvals")
    public ResponseEntity<List<OrderResponse>> getPendingApprovals(@RequestHeader(value = "X-User-Role", required = false) String role) {
        if (!"PHARMACIST".equalsIgnoreCase(role) && !"ADMIN".equalsIgnoreCase(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(orderService.getPendingApprovals());
    }

    @PutMapping("/{id}/approve")
    public ResponseEntity<OrderResponse> approveOrder(@RequestHeader(value = "X-User-Role", required = false) String role,
                                                      @PathVariable("id") Long id) {
        if (!"PHARMACIST".equalsIgnoreCase(role) && !"ADMIN".equalsIgnoreCase(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(orderService.approveOrder(id));
    }

    @PutMapping("/{id}/delivery/assign")
    public ResponseEntity<OrderResponse> assignDelivery(@RequestHeader(value = "X-User-Role", required = false) String role,
                                                        @PathVariable("id") Long id,
                                                        @RequestParam("partnerId") Long partnerId) {
        if (!"ADMIN".equalsIgnoreCase(role) && !"PHARMACIST".equalsIgnoreCase(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(orderService.assignDeliveryPartner(id, partnerId));
    }

    @GetMapping("/delivery/assigned")
    public ResponseEntity<List<OrderResponse>> getAssigned(@RequestHeader("X-User-Id") Long partnerId,
                                                           @RequestHeader(value = "X-User-Role", required = false) String role) {
        if (!"DELIVERY_PARTNER".equalsIgnoreCase(role) && !"ADMIN".equalsIgnoreCase(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(orderService.getAssignedOrders(partnerId));
    }

    @PutMapping("/{id}/delivery/status")
    public ResponseEntity<OrderResponse> updateDeliveryStatus(@RequestHeader(value = "X-User-Role", required = false) String role,
                                                              @PathVariable("id") Long id,
                                                              @RequestParam("status") String status) {
        if (!"DELIVERY_PARTNER".equalsIgnoreCase(role) && !"ADMIN".equalsIgnoreCase(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(orderService.updateDeliveryStatus(id, status));
    }
}
