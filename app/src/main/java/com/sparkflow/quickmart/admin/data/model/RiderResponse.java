package com.sparkflow.quickmart.admin.data.model;

public class RiderResponse {
    private Long id;
    private String firstName;
    private String lastName;
    private String phone;
    private String profileImageUrl;
    private String status;
    private Boolean isOnline;
    private Boolean isBusy;
    private String nicNumber;
    private String nicFrontImageUrl;
    private String nicBackImageUrl;
    private String licenseFrontImageUrl;
    private String licenseBackImageUrl;
    private Double averageRating;
    private Long totalDeliveries;
    private String createdAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getProfileImageUrl() {
        return profileImageUrl;
    }

    public void setProfileImageUrl(String profileImageUrl) {
        this.profileImageUrl = profileImageUrl;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Boolean getIsOnline() {
        return isOnline;
    }

    public void setIsOnline(Boolean online) {
        isOnline = online;
    }

    public Boolean getIsBusy() {
        return isBusy;
    }

    public void setIsBusy(Boolean busy) {
        isBusy = busy;
    }

    public String getNicNumber() {
        return nicNumber;
    }

    public void setNicNumber(String nicNumber) {
        this.nicNumber = nicNumber;
    }

    public String getNicFrontImageUrl() {
        return nicFrontImageUrl;
    }

    public void setNicFrontImageUrl(String nicFrontImageUrl) {
        this.nicFrontImageUrl = nicFrontImageUrl;
    }

    public String getNicBackImageUrl() {
        return nicBackImageUrl;
    }

    public void setNicBackImageUrl(String nicBackImageUrl) {
        this.nicBackImageUrl = nicBackImageUrl;
    }

    public String getLicenseFrontImageUrl() {
        return licenseFrontImageUrl;
    }

    public void setLicenseFrontImageUrl(String licenseFrontImageUrl) {
        this.licenseFrontImageUrl = licenseFrontImageUrl;
    }

    public String getLicenseBackImageUrl() {
        return licenseBackImageUrl;
    }

    public void setLicenseBackImageUrl(String licenseBackImageUrl) {
        this.licenseBackImageUrl = licenseBackImageUrl;
    }

    public Double getAverageRating() {
        return averageRating;
    }

    public void setAverageRating(Double averageRating) {
        this.averageRating = averageRating;
    }

    public Long getTotalDeliveries() {
        return totalDeliveries;
    }

    public void setTotalDeliveries(Long totalDeliveries) {
        this.totalDeliveries = totalDeliveries;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }
}