package com.halisaha.reservation.service;

import com.halisaha.reservation.entity.Reservation;
import com.halisaha.reservation.repository.ReservationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReservationService {

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private NotificationService notificationService;

    public List<Reservation> getUserReservations(Long userId) {
        return reservationRepository.findByUserId(userId);
    }

    public Reservation createReservation(Reservation reservation) {
        // Çakışma kontrolü veritabanı Trigger'ı veya Constraint'i tarafından yapılacak
        // Biz burada direkt save ediyoruz, hata olursa Controller yakalayacak
        reservation.setStatus("PENDING");
        return reservationRepository.save(reservation);
    }

    public void cancelReservation(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Rezervasyon bulunamadı"));
        reservation.setStatus("CANCELLED");
        reservationRepository.save(reservation);
    }

    public List<Reservation> getPendingReservations(Long managerId) {
        if (managerId != null) {
            return reservationRepository.findByFacility_Owner_IdAndStatus(managerId, "PENDING");
        }
        // Fallback or Admin view: return all pending
        return reservationRepository.findAll().stream()
                .filter(r -> "PENDING".equals(r.getStatus()))
                .collect(java.util.stream.Collectors.toList());
    }

    public void updateStatus(Long id, String status) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Rezervasyon bulunamadı"));

        String oldStatus = reservation.getStatus();
        reservation.setStatus(status);
        reservationRepository.save(reservation);

        // Notify user if status changed
        if (!status.equals(oldStatus)) {
            String message = "Rezervasyon durumunuz güncellendi: "
                    + (status.equals("CONFIRMED") ? "ONAYLANDI ✅"
                            : status.equals("REJECTED") ? "REDDEDİLDİ ❌" : status);

            notificationService.createNotification(reservation.getUser().getId(), message, "RESERVATION_STATUS");
        }
    }

    public java.util.List<com.halisaha.reservation.dto.TimeSlotDto> getAvailableSlots(Long facilityId,
            java.time.LocalDate date) {
        List<Reservation> existingReservations = reservationRepository.findByFacility_IdAndReservationDate(facilityId,
                date);
        java.util.List<com.halisaha.reservation.dto.TimeSlotDto> slots = new java.util.ArrayList<>();

        // Bugünü ve şu anki saati al
        java.time.LocalDate today = java.time.LocalDate.now();
        java.time.LocalTime now = java.time.LocalTime.now();

        // 10:00 to 23:00 (1 hour intervals)
        for (int hour = 10; hour <= 23; hour++) {
            // String timeStr = String.format("%02d:00:00", hour);
            java.time.LocalTime currentSlotTime = java.time.LocalTime.of(hour, 0);

            boolean isBooked = existingReservations.stream()
                    .anyMatch(r -> r.getStartTime().equals(currentSlotTime) && !r.getStatus().equals("CANCELLED"));

            String status;

            // Tarih geçmişse veya (bugünse ve saat geçmişse) -> KAPALI
            if (date.isBefore(today)) {
                status = "CLOSED";
            } else if (date.equals(today) && currentSlotTime.isBefore(now)) {
                status = "CLOSED";
            } else {
                status = isBooked ? "BOOKED" : "AVAILABLE";
            }

            // Format for Frontend: "10:00"
            String displayTime = String.format("%02d:00", hour);
            slots.add(new com.halisaha.reservation.dto.TimeSlotDto(displayTime, status));
        }
        return slots;
    }
}
