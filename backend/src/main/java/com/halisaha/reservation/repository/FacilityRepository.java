package com.halisaha.reservation.repository;

import com.halisaha.reservation.entity.Facility;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FacilityRepository extends JpaRepository<Facility, Long>,
                org.springframework.data.jpa.repository.JpaSpecificationExecutor<Facility> {
        List<Facility> findByNameContainingIgnoreCase(String name);

        List<Facility> findByOwnerId(Long ownerId);

        @org.springframework.data.jpa.repository.Query(value = "SELECT calculate_facility_revenue(:facilityId, :startDate, :endDate)", nativeQuery = true)
        Double calculateRevenue(@org.springframework.data.repository.query.Param("facilityId") Long facilityId,
                        @org.springframework.data.repository.query.Param("startDate") java.time.LocalDate startDate,
                        @org.springframework.data.repository.query.Param("endDate") java.time.LocalDate endDate);
}
