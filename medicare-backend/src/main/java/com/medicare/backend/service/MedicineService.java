package com.medicare.backend.service;

import com.medicare.backend.dto.MedicineDto;
import com.medicare.backend.entity.Category;
import com.medicare.backend.entity.Medicine;
import com.medicare.backend.repository.CategoryRepository;
import com.medicare.backend.repository.MedicineRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class MedicineService {

    @Autowired
    private MedicineRepository medicineRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    public List<MedicineDto> getAllMedicines() {
        return medicineRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public MedicineDto getMedicineById(Long id) {
        Medicine medicine = medicineRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Medicine not found"));
        return convertToDto(medicine);
    }

    public List<MedicineDto> getMedicinesByCategory(Long categoryId) {
        return medicineRepository.findByCategoryId(categoryId).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public List<MedicineDto> searchMedicines(String query) {
        return medicineRepository.findByNameContainingIgnoreCaseOrBrandContainingIgnoreCase(query, query).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public MedicineDto createMedicine(MedicineDto dto) {
        Category category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category not found"));

        Medicine medicine = Medicine.builder()
                .name(dto.getName())
                .brand(dto.getBrand())
                .manufacturer(dto.getManufacturer())
                .description(dto.getDescription())
                .price(dto.getPrice())
                .category(category)
                .prescriptionRequired(dto.isPrescriptionRequired())
                .imageUrl(dto.getImageUrl())
                .build();

        medicine = medicineRepository.save(medicine);
        return convertToDto(medicine);
    }

    @Transactional
    public MedicineDto updateMedicine(Long id, MedicineDto dto) {
        Medicine medicine = medicineRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Medicine not found"));

        Category category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category not found"));

        medicine.setName(dto.getName());
        medicine.setBrand(dto.getBrand());
        medicine.setManufacturer(dto.getManufacturer());
        medicine.setDescription(dto.getDescription());
        medicine.setPrice(dto.getPrice());
        medicine.setCategory(category);
        medicine.setPrescriptionRequired(dto.isPrescriptionRequired());
        medicine.setImageUrl(dto.getImageUrl());

        medicine = medicineRepository.save(medicine);
        return convertToDto(medicine);
    }

    @Transactional
    public void deleteMedicine(Long id) {
        medicineRepository.deleteById(id);
    }

    public MedicineDto convertToDto(Medicine medicine) {
        return MedicineDto.builder()
                .id(medicine.getId())
                .name(medicine.getName())
                .brand(medicine.getBrand())
                .manufacturer(medicine.getManufacturer())
                .description(medicine.getDescription())
                .price(medicine.getPrice())
                .categoryId(medicine.getCategory() != null ? medicine.getCategory().getId() : null)
                .categoryName(medicine.getCategory() != null ? medicine.getCategory().getName() : null)
                .prescriptionRequired(medicine.isPrescriptionRequired())
                .imageUrl(medicine.getImageUrl())
                .build();
    }
}
