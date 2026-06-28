package com.medicare.backend.repository;

import com.medicare.backend.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByCustomerId(Long customerId);
    List<Order> findByStatus(String status);
    List<Order> findByDeliveryPartnerId(Long deliveryPartnerId);
    java.util.Optional<Order> findByPrescriptionId(Long prescriptionId);
}
