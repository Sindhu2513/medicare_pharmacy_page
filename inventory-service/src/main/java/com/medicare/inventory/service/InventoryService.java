package com.medicare.inventory.service;

import com.medicare.inventory.dto.InventoryDto;
import com.medicare.inventory.entity.Inventory;
import com.medicare.inventory.entity.StockTransaction;
import com.medicare.inventory.repository.InventoryRepository;
import com.medicare.inventory.repository.StockTransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InventoryService {

    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private StockTransactionRepository transactionRepository;

    public InventoryDto getStock(Long medicineId) {
        Inventory inv = inventoryRepository.findByMedicineId(medicineId)
                .orElse(Inventory.builder()
                        .medicineId(medicineId)
                        .quantity(0)
                        .minThreshold(10)
                        .build());
        return convertToDto(inv);
    }

    @Transactional
    public InventoryDto addStock(Long medicineId, Integer quantity, String remarks) {
        Inventory inv = inventoryRepository.findByMedicineId(medicineId)
                .orElse(Inventory.builder()
                        .medicineId(medicineId)
                        .quantity(0)
                        .minThreshold(10)
                        .build());

        inv.setQuantity(inv.getQuantity() + quantity);
        inv = inventoryRepository.save(inv);

        StockTransaction tx = StockTransaction.builder()
                .medicineId(medicineId)
                .quantity(quantity)
                .transactionType("ADDED")
                .remarks(remarks)
                .build();
        transactionRepository.save(tx);

        return convertToDto(inv);
    }

    @Transactional
    public void reserveStock(Long medicineId, Integer quantity, Long orderId) {
        Inventory inv = inventoryRepository.findByMedicineId(medicineId)
                .orElseThrow(() -> new RuntimeException("Medicine not found in inventory: ID " + medicineId));

        if (inv.getQuantity() < quantity) {
            throw new RuntimeException("Insufficient stock for Medicine ID: " + medicineId + ". Available: " + inv.getQuantity() + ", Requested: " + quantity);
        }

        inv.setQuantity(inv.getQuantity() - quantity);
        inventoryRepository.save(inv);

        StockTransaction tx = StockTransaction.builder()
                .medicineId(medicineId)
                .quantity(quantity)
                .transactionType("RESERVED")
                .remarks("Reserved for Order ID: " + orderId)
                .build();
        transactionRepository.save(tx);

        if (inv.getQuantity() <= inv.getMinThreshold()) {
            System.out.println("ALERT: Stock low for Medicine ID " + medicineId + ". Current stock: " + inv.getQuantity());
            // An event could be published here to notify admin
        }
    }

    private InventoryDto convertToDto(Inventory inv) {
        return InventoryDto.builder()
                .id(inv.getId())
                .medicineId(inv.getMedicineId())
                .quantity(inv.getQuantity())
                .minThreshold(inv.getMinThreshold())
                .build();
    }
}
