package com.sparkflow.quickmart.admin.data.model;

public class CreateCategoryRequest {
    private String name;
    private String description;
    private String imageUrl;
    private Integer displayOrder;

    public CreateCategoryRequest() {
    }

    public CreateCategoryRequest(String name, String description, String imageUrl, Integer displayOrder) {
        this.name = name;
        this.description = description;
        this.imageUrl = imageUrl;
        this.displayOrder = displayOrder;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public Integer getDisplayOrder() {
        return displayOrder;
    }

    public void setDisplayOrder(Integer displayOrder) {
        this.displayOrder = displayOrder;
    }
}