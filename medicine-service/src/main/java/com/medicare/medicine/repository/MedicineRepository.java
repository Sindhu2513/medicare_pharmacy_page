package com.medicare.medicine.repository;

import com.medicare.medicine.entity.Medicine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MedicineRepository extends JpaRepository<Medicine, Long> {
    List<Medicine> findByCategoryId(Long categoryId);
    List<Medicine> findByNameContainingIgnoreCaseOrBrandContainingIgnoreCase(String name, String brand);
}
