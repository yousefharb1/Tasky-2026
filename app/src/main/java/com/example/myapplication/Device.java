package com.example.myapplication;

import java.io.Serializable;

public class Device implements Serializable {

    private static final long serialVersionUID = 1L;

    private int id;
    private int userId;

    private String name;
    private String category;
    private String brand;
    private String model;
    private String serialNumber;

    private String purchaseDate;
    private String warrantyDate;
    private String status;

    private String serviceCenter;
    private String servicePhone;
    private String serviceEmail;

    private String notes;
    private String imageUri;

    public Device() {
        status = "Working Well";
    }

    public Device(
            int id,
            int userId,
            String name,
            String category,
            String brand,
            String model,
            String serialNumber,
            String purchaseDate,
            String warrantyDate,
            String status,
            String serviceCenter,
            String servicePhone,
            String serviceEmail,
            String notes,
            String imageUri
    ) {
        this.id = id;
        this.userId = userId;
        this.name = safe(name);
        this.category = safe(category);
        this.brand = safe(brand);
        this.model = safe(model);
        this.serialNumber = safe(serialNumber);
        this.purchaseDate = safe(purchaseDate);
        this.warrantyDate = safe(warrantyDate);

        if (status == null || status.trim().isEmpty()) {
            this.status = "Working Well";
        } else {
            this.status = status.trim();
        }

        this.serviceCenter = safe(serviceCenter);
        this.servicePhone = safe(servicePhone);
        this.serviceEmail = safe(serviceEmail);
        this.notes = safe(notes);
        this.imageUri = safe(imageUri);
    }

    private String safe(String value) {
        return value == null ? "" : value.trim();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = safe(name);
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = safe(category);
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = safe(brand);
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = safe(model);
    }

    public String getSerialNumber() {
        return serialNumber;
    }

    public void setSerialNumber(String serialNumber) {
        this.serialNumber = safe(serialNumber);
    }

    public String getPurchaseDate() {
        return purchaseDate;
    }

    public void setPurchaseDate(String purchaseDate) {
        this.purchaseDate = safe(purchaseDate);
    }

    public String getWarrantyDate() {
        return warrantyDate;
    }

    public void setWarrantyDate(String warrantyDate) {
        this.warrantyDate = safe(warrantyDate);
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        if (status == null || status.trim().isEmpty()) {
            this.status = "Working Well";
        } else {
            this.status = status.trim();
        }
    }

    public String getServiceCenter() {
        return serviceCenter;
    }

    public void setServiceCenter(String serviceCenter) {
        this.serviceCenter = safe(serviceCenter);
    }

    public String getServicePhone() {
        return servicePhone;
    }

    public void setServicePhone(String servicePhone) {
        this.servicePhone = safe(servicePhone);
    }

    public String getServiceEmail() {
        return serviceEmail;
    }

    public void setServiceEmail(String serviceEmail) {
        this.serviceEmail = safe(serviceEmail);
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = safe(notes);
    }

    public String getImageUri() {
        return imageUri;
    }

    public void setImageUri(String imageUri) {
        this.imageUri = safe(imageUri);
    }
}