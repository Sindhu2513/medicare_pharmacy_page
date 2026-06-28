package com.medicare.medicine.controller;

import com.medicare.medicine.dto.MedicineDto;
import com.medicare.medicine.service.MedicineService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/medicines")
public class MedicineController {

    @Autowired
    private MedicineService medicineService;

    @GetMapping
    public ResponseEntity<List<MedicineDto>> getAllMedicines() {
        return ResponseEntity.ok(medicineService.getAllMedicines());
    }

    @GetMapping("/{id}")
    public ResponseEntity<MedicineDto> getMedicineById(@PathVariable("id") Long id) {
        return ResponseEntity.ok(medicineService.getMedicineById(id));
    }

    @GetMapping("/category/{categoryId}")
    public ResponseEntity<List<MedicineDto>> getMedicinesByCategory(@PathVariable("categoryId") Long categoryId) {
        return ResponseEntity.ok(medicineService.getMedicinesByCategory(categoryId));
    }

    @GetMapping("/search")
    public ResponseEntity<List<MedicineDto>> searchMedicines(@RequestParam("query") String query) {
        return ResponseEntity.ok(medicineService.searchMedicines(query));
    }

    @PostMapping
    public ResponseEntity<MedicineDto> createMedicine(@RequestHeader(value = "X-User-Role", required = false) String role, 
                                                      @RequestBody MedicineDto dto) {
        if (!"ADMIN".equalsIgnoreCase(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(medicineService.createMedicine(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<MedicineDto> updateMedicine(@RequestHeader(value = "X-User-Role", required = false) String role, 
                                                      @PathVariable("id") Long id, 
                                                      @RequestBody MedicineDto dto) {
        if (!"ADMIN".equalsIgnoreCase(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(medicineService.updateMedicine(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMedicine(@RequestHeader(value = "X-User-Role", required = false) String role, 
                                                @PathVariable("id") Long id) {
        if (!"ADMIN".equalsIgnoreCase(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        medicineService.deleteMedicine(id);
        return ResponseEntity.ok().build();
    }
}
