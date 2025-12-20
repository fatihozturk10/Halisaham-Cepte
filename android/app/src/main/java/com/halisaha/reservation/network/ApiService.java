package com.halisaha.reservation.network;

import com.halisaha.reservation.model.AuthResponse;
import com.halisaha.reservation.model.Facility;
import com.halisaha.reservation.model.LoginRequest;
import com.halisaha.reservation.model.RegisterRequest;
import com.halisaha.reservation.model.Reservation;
import com.halisaha.reservation.model.User;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;
import com.halisaha.reservation.model.TimeSlotDto;

public interface ApiService {

        @POST("api/auth/login")
        Call<AuthResponse> login(@Body LoginRequest request);

        @POST("api/auth/register")
        Call<User> register(@Body RegisterRequest request);

        @GET("api/facilities")
        Call<List<Facility>> getFacilities();

        @POST("api/facilities/search")
        Call<List<Facility>> searchFacilities(@Body com.halisaha.reservation.model.FacilitySearchRequest request);

        @GET("api/facilities/revenue")
        Call<Double> calculateRevenue(
                        @Query("ownerId") Long ownerId,
                        @Query("startDate") String startDate,
                        @Query("endDate") String endDate);

        @GET("api/facilities/owner/{id}")
        Call<List<Facility>> getFacilitiesByOwner(@Path("id") Long ownerId);

        @POST("api/reservations")
        Call<Reservation> createReservation(@Body Reservation reservation);

        @GET("api/reservations/user/{userId}")
        Call<List<Reservation>> getUserReservations(@Path("userId") Long userId);

        @GET("api/reservations/availability")
        Call<List<TimeSlotDto>> getAvailability(@Query("facilityId") Long facilityId, @Query("date") String date);

        @GET("api/facilities/{id}")
        Call<Facility> getFacility(@Path("id") Long id);

        @retrofit2.http.POST("api/facilities")
        Call<Facility> createFacility(@Body Facility facility);

        @retrofit2.http.PUT("api/facilities/{id}")
        Call<Facility> updateFacility(@Path("id") Long id, @Body Facility facility);

        @retrofit2.http.DELETE("api/facilities/{id}")
        Call<Void> deleteFacility(@Path("id") Long id);

        @GET("api/reservations/pending")
        Call<List<Reservation>> getPendingReservations(@Query("managerId") Long managerId);

        @retrofit2.http.PUT("api/reservations/{id}/status")
        Call<Void> updateReservationStatus(@Path("id") Long id, @Query("status") String status);

        @retrofit2.http.DELETE("api/reservations/{id}")
        Call<Void> cancelReservation(@Path("id") Long id);

        @retrofit2.http.POST("api/facilities/{id}/image")
        @retrofit2.http.Multipart
        Call<okhttp3.ResponseBody> uploadImage(@Path("id") Long id,
                        @retrofit2.http.Part okhttp3.MultipartBody.Part file);

        // User Endpoints
        @GET("api/users/{id}")
        Call<User> getUser(@Path("id") Long id);

        @retrofit2.http.PUT("api/users/{id}")
        Call<User> updateUser(@Path("id") Long id, @Body com.halisaha.reservation.model.UserUpdateRequest request);

        // Notification Endpoints
        @GET("api/notifications/user/{userId}")
        Call<List<com.halisaha.reservation.model.Notification>> getUserNotifications(@Path("userId") Long userId);

        @GET("api/notifications/user/{userId}/unread-count")
        Call<Long> getUnreadNotificationCount(@Path("userId") Long userId);

        @retrofit2.http.PUT("api/notifications/{id}/read")
        Call<Void> markNotificationAsRead(@Path("id") Long id);

        // Auth - Forgot Password
        @POST("api/auth/forgot-password")
        Call<okhttp3.ResponseBody> forgotPassword(@Body com.halisaha.reservation.model.ForgotPasswordRequest request);

        @POST("api/auth/reset-password")
        Call<okhttp3.ResponseBody> resetPassword(@Body com.halisaha.reservation.model.ResetPasswordRequest request);

        // Reviews
        @POST("api/reviews")
        Call<com.halisaha.reservation.model.Review> addReview(
                        @Body com.halisaha.reservation.model.CreateReviewRequest request);

        @GET("api/reviews/facility/{facilityId}")
        Call<List<com.halisaha.reservation.model.Review>> getReviewsByFacility(@Path("facilityId") Long facilityId);

        @retrofit2.http.PUT("api/reviews/{id}")
        Call<com.halisaha.reservation.model.Review> updateReview(@Path("id") Long id,
                        @Body com.halisaha.reservation.model.CreateReviewRequest request);

        @retrofit2.http.DELETE("api/reviews/{id}")
        Call<Void> deleteReview(@Path("id") Long id, @Query("userId") Long userId);
}
