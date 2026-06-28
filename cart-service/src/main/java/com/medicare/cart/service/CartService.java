package com.medicare.cart.service;

import com.medicare.cart.client.MedicineClient;
import com.medicare.cart.dto.CartDto;
import com.medicare.cart.dto.CartItemDto;
import com.medicare.cart.dto.MedicineDto;
import com.medicare.cart.entity.CartItem;
import com.medicare.cart.repository.CartItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class CartService {

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private MedicineClient medicineClient;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private static final String CACHE_PREFIX = "cart:";
    private static final Duration CACHE_TTL = Duration.ofDays(7);

    public CartDto getCart(Long customerId) {
        String cacheKey = CACHE_PREFIX + customerId;
        CartDto cachedCart = (CartDto) redisTemplate.opsForValue().get(cacheKey);

        if (cachedCart != null) {
            System.out.println("Serving cart from Redis cache for customer ID: " + customerId);
            return cachedCart;
        }

        System.out.println("Redis cache miss. Loading cart from MySQL for customer ID: " + customerId);
        List<CartItem> dbItems = cartItemRepository.findByCustomerId(customerId);
        
        List<CartItemDto> itemDtos = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        boolean rxRequired = false;

        for (CartItem item : dbItems) {
            try {
                MedicineDto medicine = medicineClient.getMedicineById(item.getMedicineId()).getBody();
                if (medicine != null) {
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
            } catch (Exception e) {
                System.err.println("Could not load details for medicine ID: " + item.getMedicineId() + ". Error: " + e.getMessage());
            }
        }

        CartDto cartDto = CartDto.builder()
                .customerId(customerId)
                .items(itemDtos)
                .totalAmount(total)
                .prescriptionRequired(rxRequired)
                .build();

        // Write back to Cache
        redisTemplate.opsForValue().set(cacheKey, cartDto, CACHE_TTL);

        return cartDto;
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

        evictCache(customerId);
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

        evictCache(customerId);
        return getCart(customerId);
    }

    @Transactional
    public CartDto removeFromCart(Long customerId, Long medicineId) {
        CartItem item = cartItemRepository.findByCustomerIdAndMedicineId(customerId, medicineId)
                .orElseThrow(() -> new RuntimeException("Item not found in cart"));

        cartItemRepository.delete(item);
        evictCache(customerId);
        return getCart(customerId);
    }

    @Transactional
    public void clearCart(Long customerId) {
        cartItemRepository.deleteByCustomerId(customerId);
        evictCache(customerId);
    }

    private void evictCache(Long customerId) {
        String cacheKey = CACHE_PREFIX + customerId;
        redisTemplate.delete(cacheKey);
        System.out.println("Evicted cart cache for customer ID: " + customerId);
    }
}
