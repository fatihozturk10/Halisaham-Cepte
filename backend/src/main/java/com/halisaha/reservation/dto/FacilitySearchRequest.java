package com.halisaha.reservation.dto;

public class FacilitySearchRequest {
    private String name;
    private Double minPrice;
    private Double maxPrice;
    private String sortDirection; // "ASC" or "DESC"

    public FacilitySearchRequest() {
    }

    public FacilitySearchRequest(String name, Double minPrice, Double maxPrice, String sortDirection) {
        this.name = name;
        this.minPrice = minPrice;
        this.maxPrice = maxPrice;
        this.sortDirection = sortDirection;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Double getMinPrice() {
        return minPrice;
    }

    public void setMinPrice(Double minPrice) {
        this.minPrice = minPrice;
    }

    public Double getMaxPrice() {
        return maxPrice;
    }

    public void setMaxPrice(Double maxPrice) {
        this.maxPrice = maxPrice;
    }

    public String getSortDirection() {
        return sortDirection;
    }

    public void setSortDirection(String sortDirection) {
        this.sortDirection = sortDirection;
    }
}
