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
public class UserProfileDto {
    private Long id;
    private Long userId;
    private String firstName;
    private String lastName;
    private String phone;
    private String address;
    private String gender;
    private LocalDate dateOfBirth;
}
