package com.medicare.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CartItemDto {
    private Long id;
    private Long medicineId;
    private String medicineName;
    private String brand;
    private BigDecimal price;
    private Integer quantity;
    private String imageUrl;
    private boolean prescriptionRequired;
}
