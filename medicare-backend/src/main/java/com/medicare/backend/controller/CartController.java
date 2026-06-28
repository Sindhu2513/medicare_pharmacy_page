package com.medicare.backend.controller;

import com.medicare.backend.dto.CartDto;
import com.medicare.backend.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/cart")
public class CartController {

    @Autowired
    private CartService cartService;

    @GetMapping
    public ResponseEntity<CartDto> getCart(@RequestHeader("X-User-Id") Long customerId) {
        return ResponseEntity.ok(cartService.getCart(customerId));
    }

    @PostMapping("/add")
    public ResponseEntity<CartDto> addToCart(@RequestHeader("X-User-Id") Long customerId, 
                                             @RequestParam("medicineId") Long medicineId, 
                                             @RequestParam(value = "quantity", defaultValue = "1") Integer quantity) {
        return ResponseEntity.ok(cartService.addToCart(customerId, medicineId, quantity));
    }

    @PutMapping("/update")
    public ResponseEntity<CartDto> updateQuantity(@RequestHeader("X-User-Id") Long customerId, 
                                                   @RequestParam("medicineId") Long medicineId, 
                                                   @RequestParam("quantity") Integer quantity) {
        return ResponseEntity.ok(cartService.updateQuantity(customerId, medicineId, quantity));
    }

    @DeleteMapping("/remove/{medicineId}")
    public ResponseEntity<CartDto> removeFromCart(@RequestHeader("X-User-Id") Long customerId, 
                                                   @PathVariable("medicineId") Long medicineId) {
        return ResponseEntity.ok(cartService.removeFromCart(customerId, medicineId));
    }

    @DeleteMapping("/clear")
    public ResponseEntity<Void> clearCart(@RequestHeader("X-User-Id") Long customerId) {
        cartService.clearCart(customerId);
        return ResponseEntity.ok().build();
    }
}
