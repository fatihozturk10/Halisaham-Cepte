package com.halisaha.reservation.model;

public class FacilitySearchRequest {
    private String name;
    private Double minPrice;
    private Double maxPrice;
    private String sortDirection;

    public FacilitySearchRequest(String name, Double minPrice, Double maxPrice, String sortDirection) {
        this.name = name;
        this.minPrice = minPrice;
        this.maxPrice = maxPrice;
        this.sortDirection = sortDirection;
    }

    // Getters
    public String getName() {
        return name;
    }

    public Double getMinPrice() {
        return minPrice;
    }

    public Double getMaxPrice() {
        return maxPrice;
    }

    public String getSortDirection() {
        return sortDirection;
    }
}
