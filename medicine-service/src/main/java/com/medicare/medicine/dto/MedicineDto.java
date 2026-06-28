package com.medicare.medicine.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MedicineDto {
    private Long id;
    private String name;
    private String brand;
    private String manufacturer;
    private String description;
    private BigDecimal price;
    private Long categoryId;
    private String categoryName;
    private boolean prescriptionRequired;
    private String imageUrl;
}
