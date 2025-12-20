package com.halisaha.reservation.controller;

import com.halisaha.reservation.entity.Reservation;
import com.halisaha.reservation.service.ReservationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    @Autowired
    private ReservationService reservationService;

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Reservation>> getUserReservations(@PathVariable Long userId) {
        return ResponseEntity.ok(reservationService.getUserReservations(userId));
    }

    @PostMapping
    public ResponseEntity<?> createReservation(@RequestBody Reservation reservation) {
        try {
            return ResponseEntity.ok(reservationService.createReservation(reservation));
        } catch (Exception e) {
            // Veritabanı constraint veya trigger hatası olabilir
            return ResponseEntity.badRequest().body("Rezervasyon oluşturulamadı: " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> cancelReservation(@PathVariable Long id) {
        try {
            reservationService.cancelReservation(id);
            return ResponseEntity.ok("Rezervasyon iptal edildi.");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Hata: " + e.getMessage());
        }
    }

    @GetMapping("/pending")
    public ResponseEntity<List<Reservation>> getPendingReservations(@RequestParam(required = false) Long managerId) {
        return ResponseEntity.ok(reservationService.getPendingReservations(managerId));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(@PathVariable Long id, @RequestParam String status) {
        try {
            reservationService.updateStatus(id, status);
            return ResponseEntity.ok("Durum güncellendi.");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Hata: " + e.getMessage());
        }
    }

    @GetMapping("/availability")
    public ResponseEntity<?> getAvailability(@RequestParam Long facilityId, @RequestParam String date) {
        try {
            // String date to LocalDate
            java.time.LocalDate localDate = java.time.LocalDate.parse(date);
            return ResponseEntity.ok(reservationService.getAvailableSlots(facilityId, localDate));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Hata: " + e.getMessage());
        }
    }
}
