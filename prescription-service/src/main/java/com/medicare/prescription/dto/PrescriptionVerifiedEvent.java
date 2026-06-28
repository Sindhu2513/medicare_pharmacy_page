package com.medicare.prescription.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PrescriptionVerifiedEvent implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long prescriptionId;
    private Long customerId;
    private String status; // VERIFIED, REJECTED
    private Long verifiedBy;
    private String remarks;
}
