package com.halisaha.reservation.service;

import com.halisaha.reservation.entity.Facility;
import com.halisaha.reservation.repository.FacilityRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FacilityService {

    @Autowired
    private FacilityRepository facilityRepository;

    public List<Facility> getAllFacilities() {
        return facilityRepository.findAll();
    }

    public Facility createFacility(Facility facility) {
        return facilityRepository.save(facility);
    }

    public Facility getFacilityById(Long id) {
        return facilityRepository.findById(id).orElseThrow(() -> new RuntimeException("Saha bulunamadı"));
    }

    @Autowired
    private com.halisaha.reservation.repository.ReservationRepository reservationRepository;

    @Autowired
    private com.halisaha.reservation.repository.ReviewRepository reviewRepository;

    @org.springframework.transaction.annotation.Transactional
    public void deleteFacility(Long id) {
        // 1. Delete all reservations for this facility
        java.util.List<com.halisaha.reservation.entity.Reservation> reservations = reservationRepository
                .findByFacility_Id(id);
        reservationRepository.deleteAll(reservations);

        // 2. Delete all reviews for this facility
        java.util.List<com.halisaha.reservation.entity.Review> reviews = reviewRepository.findByFacility_Id(id);
        reviewRepository.deleteAll(reviews);

        // 3. Delete the facility itself
        facilityRepository.deleteById(id);
    }

    public List<Facility> getFacilitiesByOwner(Long ownerId) {
        return facilityRepository.findByOwnerId(ownerId);
    }

    public List<Facility> searchFacilities(com.halisaha.reservation.dto.FacilitySearchRequest request) {
        org.springframework.data.domain.Sort sort = org.springframework.data.domain.Sort.unsorted();

        if (request.getSortDirection() != null) {
            if (request.getSortDirection().equalsIgnoreCase("ASC")) {
                sort = org.springframework.data.domain.Sort.by(org.springframework.data.domain.Sort.Direction.ASC,
                        "pricePerHour");
            } else if (request.getSortDirection().equalsIgnoreCase("DESC")) {
                sort = org.springframework.data.domain.Sort.by(org.springframework.data.domain.Sort.Direction.DESC,
                        "pricePerHour");
            }
        }

        org.springframework.data.jpa.domain.Specification<Facility> spec = org.springframework.data.jpa.domain.Specification
                .where(null);

        if (request.getName() != null && !request.getName().isEmpty()) {
            String nameLower = "%" + request.getName().toLowerCase() + "%";
            spec = spec.and((root, query, cb) -> cb.like(cb.lower(root.get("name")), nameLower));
        }

        if (request.getMinPrice() != null) {
            spec = spec.and((root, query, cb) -> cb.ge(root.get("pricePerHour"), request.getMinPrice()));
        }

        if (request.getMaxPrice() != null) {
            spec = spec.and((root, query, cb) -> cb.le(root.get("pricePerHour"), request.getMaxPrice()));
        }

        return facilityRepository.findAll(spec, sort);
    }

    public Facility updateFacility(Long id, Facility facilityDetails) {
        Facility facility = getFacilityById(id);
        facility.setName(facilityDetails.getName());
        facility.setAddress(facilityDetails.getAddress());
        facility.setPricePerHour(facilityDetails.getPricePerHour());
        facility.setFeatures(facilityDetails.getFeatures());
        return facilityRepository.save(facility);
    }

    public Double calculateTotalRevenue(Long ownerId, java.time.LocalDate startDate, java.time.LocalDate endDate) {
        List<Facility> facilities = getFacilitiesByOwner(ownerId);
        Double totalRevenue = 0.0;
        for (Facility facility : facilities) {
            Double facilityRevenue = facilityRepository.calculateRevenue(facility.getId(), startDate, endDate);
            if (facilityRevenue != null) {
                totalRevenue += facilityRevenue;
            }
        }
        return totalRevenue;
    }
}
