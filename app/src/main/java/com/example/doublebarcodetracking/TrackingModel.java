package com.example.doublebarcodetracking;

public class TrackingModel {

    public String productId;
    public String deskId;
    public String time;
    public String status;

    public TrackingModel() {}

    public TrackingModel(String productId, String deskId, String time, String status) {
        this.productId = productId;
        this.deskId = deskId;
        this.time = time;
        this.status = status;
    }
}