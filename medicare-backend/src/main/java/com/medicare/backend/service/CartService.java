package com.medicare.backend.service;

import com.medicare.backend.dto.CartDto;
import com.medicare.backend.dto.CartItemDto;
import com.medicare.backend.entity.CartItem;
import com.medicare.backend.entity.Medicine;
import com.medicare.backend.repository.CartItemRepository;
import com.medicare.backend.repository.MedicineRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class CartService {

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private MedicineRepository medicineRepository;

    public CartDto getCart(Long customerId) {
        List<CartItem> dbItems = cartItemRepository.findByCustomerId(customerId);
        
        List<CartItemDto> itemDtos = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        boolean rxRequired = false;

        for (CartItem item : dbItems) {
            Optional<Medicine> medicineOpt = medicineRepository.findById(item.getMedicineId());
            if (medicineOpt.isPresent()) {
                Medicine medicine = medicineOpt.get();
                BigDecimal subtotal = medicine.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
                total = total.add(subtotal);
                
                if (medicine.isPrescriptionRequired()) {
                    rxRequired = true;
                }

                CartItemDto itemDto = CartItemDto.builder()
                        .id(item.getId())
                        .medicineId(item.getMedicineId())
                        .medicineName(medicine.getName())
                        .brand(medicine.getBrand())
                        .price(medicine.getPrice())
                        .quantity(item.getQuantity())
                        .imageUrl(medicine.getImageUrl())
                        .prescriptionRequired(medicine.isPrescriptionRequired())
                        .build();
                itemDtos.add(itemDto);
            }
        }

        return CartDto.builder()
                .customerId(customerId)
                .items(itemDtos)
                .totalAmount(total)
                .prescriptionRequired(rxRequired)
                .build();
    }

    @Transactional
    public CartDto addToCart(Long customerId, Long medicineId, Integer quantity) {
        Optional<CartItem> existing = cartItemRepository.findByCustomerIdAndMedicineId(customerId, medicineId);

        if (existing.isPresent()) {
            CartItem item = existing.get();
            item.setQuantity(item.getQuantity() + quantity);
            cartItemRepository.save(item);
        } else {
            CartItem item = CartItem.builder()
                    .customerId(customerId)
                    .medicineId(medicineId)
                    .quantity(quantity)
                    .build();
            cartItemRepository.save(item);
        }

        return getCart(customerId);
    }

    @Transactional
    public CartDto updateQuantity(Long customerId, Long medicineId, Integer quantity) {
        CartItem item = cartItemRepository.findByCustomerIdAndMedicineId(customerId, medicineId)
                .orElseThrow(() -> new RuntimeException("Item not found in cart"));

        if (quantity <= 0) {
            cartItemRepository.delete(item);
        } else {
            item.setQuantity(quantity);
            cartItemRepository.save(item);
        }

        return getCart(customerId);
    }

    @Transactional
    public CartDto removeFromCart(Long customerId, Long medicineId) {
        CartItem item = cartItemRepository.findByCustomerIdAndMedicineId(customerId, medicineId)
                .orElseThrow(() -> new RuntimeException("Item not found in cart"));

        cartItemRepository.delete(item);
        return getCart(customerId);
    }

    @Transactional
    public void clearCart(Long customerId) {
        cartItemRepository.deleteByCustomerId(customerId);
    }
}
