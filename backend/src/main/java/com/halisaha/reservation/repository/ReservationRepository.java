package com.halisaha.reservation.repository;

import com.halisaha.reservation.entity.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByUserId(Long userId);

    List<Reservation> findByFacility_Id(Long facilityId);

    List<Reservation> findByFacility_IdAndReservationDate(Long facilityId, java.time.LocalDate reservationDate);

    List<Reservation> findByFacility_Owner_IdAndStatus(Long ownerId, String status);
}
