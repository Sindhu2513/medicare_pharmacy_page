package com.medicare.prescription.repository;

import com.medicare.prescription.entity.Prescription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PrescriptionRepository extends JpaRepository<Prescription, Long> {
    List<Prescription> findByCustomerId(Long customerId);
    List<Prescription> findByStatus(String status);
}
