package com.medicare.backend.service;

import com.medicare.backend.dto.PrescriptionDto;
import com.medicare.backend.entity.Prescription;
import com.medicare.backend.repository.PrescriptionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PrescriptionService {

    @Autowired
    private PrescriptionRepository repository;

    @Autowired
    @Lazy
    private OrderService orderService;

    @Value("${file.upload-dir:uploads}")
    private String uploadDir;

    @Transactional
    public PrescriptionDto uploadPrescription(Long customerId, MultipartFile file) throws IOException {
        File dir = new File(uploadDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        String filename = System.currentTimeMillis() + "_" + file.getOriginalFilename().replaceAll("\\s+", "_");
        Path targetLocation = Paths.get(uploadDir).resolve(filename);
        Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);

        String imageUrl = "/api/v1/prescriptions/download/" + filename;

        Prescription rx = Prescription.builder()
                .customerId(customerId)
                .imageUrl(imageUrl)
                .build();

        rx = repository.save(rx);
        return convertToDto(rx);
    }

    public List<PrescriptionDto> getPendingPrescriptions() {
        return repository.findByStatus("PENDING").stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public List<PrescriptionDto> getCustomerPrescriptions(Long customerId) {
        return repository.findByCustomerId(customerId).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public PrescriptionDto getPrescriptionById(Long id) {
        Prescription rx = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Prescription not found with ID: " + id));
        return convertToDto(rx);
    }

    @Transactional
    public PrescriptionDto verifyPrescription(Long id, Long pharmacistId, String status, String remarks) {
        Prescription rx = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Prescription not found with ID: " + id));

        rx.setStatus(status.toUpperCase());
        rx.setVerifiedByPharmacistId(pharmacistId);
        rx.setRemarks(remarks);
        rx.setVerifiedAt(LocalDateTime.now());
        rx = repository.save(rx);

        // Notify Order Service directly in-process
        orderService.handlePrescriptionVerification(rx.getId(), rx.getStatus());

        // Simulated email notification log
        System.out.println("[SIMULATED EMAIL] Prescription ID " + rx.getId() + " status updated to " + rx.getStatus());

        return convertToDto(rx);
    }

    private PrescriptionDto convertToDto(Prescription rx) {
        return PrescriptionDto.builder()
                .id(rx.getId())
                .customerId(rx.getCustomerId())
                .imageUrl(rx.getImageUrl())
                .status(rx.getStatus())
                .verifiedByPharmacistId(rx.getVerifiedByPharmacistId())
                .remarks(rx.getRemarks())
                .uploadedAt(rx.getUploadedAt())
                .verifiedAt(rx.getVerifiedAt())
                .build();
    }
}
