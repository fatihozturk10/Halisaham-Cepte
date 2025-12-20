package com.halisaha.reservation.repository;

import com.halisaha.reservation.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByFacilityIdOrderByCreatedAtDesc(Long facilityId);

    List<Review> findByFacility_Id(Long facilityId);
}
