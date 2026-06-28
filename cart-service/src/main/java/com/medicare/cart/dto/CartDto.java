package com.medicare.cart.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CartDto implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long customerId;
    private List<CartItemDto> items;
    private BigDecimal totalAmount;
    private boolean prescriptionRequired; // True if at least one item requires prescription
}
