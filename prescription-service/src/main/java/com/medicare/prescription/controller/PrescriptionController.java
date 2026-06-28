package com.medicare.prescription.controller;

import com.medicare.prescription.dto.PrescriptionDto;
import com.medicare.prescription.dto.PrescriptionVerifyDto;
import com.medicare.prescription.service.PrescriptionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@RestController
@RequestMapping("/api/v1/prescriptions")
public class PrescriptionController {

    @Autowired
    private PrescriptionService service;

    @Value("${file.upload-dir}")
    private String uploadDir;

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<PrescriptionDto> uploadPrescription(@RequestHeader("X-User-Id") Long customerId,
                                                              @RequestParam("file") MultipartFile file) throws IOException {
        return ResponseEntity.ok(service.uploadPrescription(customerId, file));
    }

    @GetMapping("/pending")
    public ResponseEntity<List<PrescriptionDto>> getPending(@RequestHeader(value = "X-User-Role", required = false) String role) {
        if (!"PHARMACIST".equalsIgnoreCase(role) && !"ADMIN".equalsIgnoreCase(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(service.getPendingPrescriptions());
    }

    @GetMapping("/customer")
    public ResponseEntity<List<PrescriptionDto>> getCustomerPrescriptions(@RequestHeader("X-User-Id") Long customerId) {
        return ResponseEntity.ok(service.getCustomerPrescriptions(customerId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PrescriptionDto> getById(@PathVariable("id") Long id) {
        return ResponseEntity.ok(service.getPrescriptionById(id));
    }

    @PutMapping("/{id}/verify")
    public ResponseEntity<PrescriptionDto> verifyPrescription(@RequestHeader("X-User-Id") Long pharmacistId,
                                                              @RequestHeader(value = "X-User-Role", required = false) String role,
                                                              @PathVariable("id") Long id,
                                                              @RequestBody PrescriptionVerifyDto verifyDto) {
        if (!"PHARMACIST".equalsIgnoreCase(role) && !"ADMIN".equalsIgnoreCase(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(service.verifyPrescription(id, pharmacistId, verifyDto.getStatus(), verifyDto.getRemarks()));
    }

    @GetMapping("/download/{filename:.+}")
    public ResponseEntity<Resource> downloadFile(@PathVariable String filename) {
        try {
            Path filePath = Paths.get(uploadDir).resolve(filename).normalize();
            Resource resource = new UrlResource(filePath.toUri());
            if (resource.exists()) {
                String contentType = "image/jpeg";
                if (filename.toLowerCase().endsWith(".png")) {
                    contentType = "image/png";
                } else if (filename.toLowerCase().endsWith(".pdf")) {
                    contentType = "application/pdf";
                }
                return ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(contentType))
                        .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + resource.getFilename() + "\"")
                        .body(resource);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (MalformedURLException ex) {
            return ResponseEntity.badRequest().build();
        }
    }
}
