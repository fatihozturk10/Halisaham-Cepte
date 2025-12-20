package com.halisaha.reservation.service;

import com.halisaha.reservation.dto.CreateReviewRequest;
import com.halisaha.reservation.entity.Facility;
import com.halisaha.reservation.entity.Review;
import com.halisaha.reservation.entity.User;
import com.halisaha.reservation.repository.FacilityRepository;
import com.halisaha.reservation.repository.ReviewRepository;
import com.halisaha.reservation.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReviewService {

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FacilityRepository facilityRepository;

    public Review addReview(CreateReviewRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new RuntimeException("Kullanıcı bulunamadı"));

        Facility facility = facilityRepository.findById(request.getFacilityId())
                .orElseThrow(() -> new RuntimeException("Saha bulunamadı"));

        Review review = new Review();
        review.setUser(user);
        review.setFacility(facility);
        review.setRating(request.getRating());
        review.setComment(request.getComment());

        return reviewRepository.save(review);
    }

    public List<Review> getReviewsByFacility(Long facilityId) {
        return reviewRepository.findByFacilityIdOrderByCreatedAtDesc(facilityId);
    }

    public Review updateReview(Long reviewId, Long userId, int newRating, String newComment) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new RuntimeException("Yorum bulunamadı"));

        if (!review.getUser().getId().equals(userId)) {
            throw new RuntimeException("Bu yorumu düzenleme yetkiniz yok.");
        }

        review.setRating(newRating);
        review.setComment(newComment);
        // Maybe update createdAt or add updatedAt field. For now keep simple.

        return reviewRepository.save(review);
    }

    public void deleteReview(Long reviewId, Long userId) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new RuntimeException("Yorum bulunamadı"));

        if (!review.getUser().getId().equals(userId)) {
            throw new RuntimeException("Bu yorumu silme yetkiniz yok.");
        }

        reviewRepository.delete(review);
    }
}
