package com.medicare.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegisterRequest {
    private String email;
    private String password;
    private String role; // CUSTOMER, PHARMACIST, DELIVERY_PARTNER
    
    // Profile information
    private String firstName;
    private String lastName;
    private String phone;
    private String address;
    private String gender;
    private LocalDate dateOfBirth;
}
