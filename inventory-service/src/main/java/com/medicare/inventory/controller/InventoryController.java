package com.medicare.inventory.controller;

import com.medicare.inventory.dto.InventoryDto;
import com.medicare.inventory.dto.StockUpdateDto;
import com.medicare.inventory.service.InventoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/inventory")
public class InventoryController {

    @Autowired
    private InventoryService inventoryService;

    @GetMapping("/{medicineId}")
    public ResponseEntity<InventoryDto> getStock(@PathVariable("medicineId") Long medicineId) {
        return ResponseEntity.ok(inventoryService.getStock(medicineId));
    }

    @PutMapping("/{medicineId}/add")
    public ResponseEntity<InventoryDto> addStock(@RequestHeader(value = "X-User-Role", required = false) String role, 
                                                 @PathVariable("medicineId") Long medicineId, 
                                                 @RequestBody StockUpdateDto updateDto) {
        if (!"ADMIN".equalsIgnoreCase(role) && !"PHARMACIST".equalsIgnoreCase(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(inventoryService.addStock(medicineId, updateDto.getQuantity(), updateDto.getRemarks()));
    }
}
