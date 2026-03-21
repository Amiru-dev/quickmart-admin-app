package com.sparkflow.quickmart.admin.data.model;

public class AssignRiderRequest {
    private Long riderId;

    public AssignRiderRequest(Long riderId) {
        this.riderId = riderId;
    }

    public Long getRiderId() {
        return riderId;
    }

    public void setRiderId(Long riderId) {
        this.riderId = riderId;
    }
}