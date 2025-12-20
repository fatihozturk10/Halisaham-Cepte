package com.halisaha.reservation.controller;

import com.halisaha.reservation.entity.Facility;
import com.halisaha.reservation.service.FacilityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/facilities")
public class FacilityController {

    @Autowired
    private FacilityService facilityService;

    @GetMapping
    public ResponseEntity<List<Facility>> getAllFacilities() {
        return ResponseEntity.ok(facilityService.getAllFacilities());
    }

    @PostMapping("/search")
    public ResponseEntity<List<Facility>> searchFacilities(
            @RequestBody com.halisaha.reservation.dto.FacilitySearchRequest request) {
        return ResponseEntity.ok(facilityService.searchFacilities(request));
    }

    @PostMapping
    public ResponseEntity<Facility> createFacility(@RequestBody Facility facility) {
        // Owner should be set by client (or extracted from token in real
        // implementation)
        return ResponseEntity.ok(facilityService.createFacility(facility));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Facility> getFacility(@PathVariable Long id) {
        return ResponseEntity.ok(facilityService.getFacilityById(id));
    }

    // List by Owner
    @GetMapping("/owner/{ownerId}")
    public ResponseEntity<List<Facility>> getFacilitiesByOwner(@PathVariable Long ownerId) {
        return ResponseEntity.ok(facilityService.getFacilitiesByOwner(ownerId));
    }

    @GetMapping("/revenue")
    public ResponseEntity<Double> getRevenue(
            @RequestParam("ownerId") Long ownerId,
            @RequestParam("startDate") String startDate,
            @RequestParam("endDate") String endDate) {
        java.time.LocalDate start = java.time.LocalDate.parse(startDate);
        java.time.LocalDate end = java.time.LocalDate.parse(endDate);
        return ResponseEntity.ok(facilityService.calculateTotalRevenue(ownerId, start, end));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Facility> updateFacility(@PathVariable Long id, @RequestBody Facility facility) {
        return ResponseEntity.ok(facilityService.updateFacility(id, facility));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFacility(@PathVariable Long id) {
        // In real world, check if requester is owner
        facilityService.deleteFacility(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/image")
    public ResponseEntity<?> uploadImage(@PathVariable Long id,
            @RequestParam("file") org.springframework.web.multipart.MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body("Dosya seçilmedi");
        }

        try {
            // Klasörü oluştur (yoksa)
            java.nio.file.Path uploadPath = java.nio.file.Paths.get("uploads");
            if (!java.nio.file.Files.exists(uploadPath)) {
                java.nio.file.Files.createDirectories(uploadPath);
            }

            // Dosya adını benzersiz yap
            String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
            java.nio.file.Path filePath = uploadPath.resolve(fileName);

            // Kaydet
            java.nio.file.Files.copy(file.getInputStream(), filePath,
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING);

            // URL oluştur
            String fileUrl = "/uploads/" + fileName;

            // Veritabanını güncelle
            Facility facility = facilityService.getFacilityById(id);
            facility.setImageUrl(fileUrl);
            facilityService.updateFacility(id, facility);

            // Return JSON object
            java.util.Map<String, String> response = new java.util.HashMap<>();
            response.put("imageUrl", fileUrl);
            return ResponseEntity.ok(response);
        } catch (java.io.IOException e) {
            return ResponseEntity.internalServerError().body("Dosya yüklenirken hata: " + e.getMessage());
        }
    }
}
