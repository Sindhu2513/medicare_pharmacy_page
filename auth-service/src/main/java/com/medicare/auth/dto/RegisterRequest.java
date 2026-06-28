package com.medicare.auth.dto;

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
    private String role; // ADMIN, CUSTOMER, PHARMACIST, DELIVERY_PARTNER
    
    // Profile Details forwarded to User Service
    private String firstName;
    private String lastName;
    private String phone;
    private String address;
    private String gender;
    private LocalDate dateOfBirth;
}
