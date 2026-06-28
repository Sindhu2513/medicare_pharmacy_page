package com.medicare.order.repository;

import com.medicare.order.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByCustomerId(Long customerId);
    List<Order> findByStatus(String status);
    List<Order> findByDeliveryPartnerId(Long deliveryPartnerId);
    Optional<Order> findByPrescriptionId(Long prescriptionId);
}
