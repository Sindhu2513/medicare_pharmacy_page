package com.medicare.notification.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PrescriptionVerifiedEvent {
    private Long prescriptionId;
    private Long customerId;
    private String status; // VERIFIED, REJECTED
    private Long verifiedBy;
    private String remarks;
}
