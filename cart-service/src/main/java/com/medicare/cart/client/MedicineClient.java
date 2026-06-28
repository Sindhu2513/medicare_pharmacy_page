package com.medicare.cart.client;

import com.medicare.cart.dto.MedicineDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "medicine-service")
public interface MedicineClient {

    @GetMapping("/api/v1/medicines/{id}")
    ResponseEntity<MedicineDto> getMedicineById(@PathVariable("id") Long id);
}
