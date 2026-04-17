package com.example.doublebarcodetracking;

public class ProblemModel {

    private String id; // Firebase key
    private String productId;
    private String productName;
    private String batchNumber;
    private String currentLocation;
    private String employeeName;
    private String problemType;
    private String status; // must have setter

    public ProblemModel() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public String getBatchNumber() { return batchNumber; }
    public void setBatchNumber(String batchNumber) { this.batchNumber = batchNumber; }

    public String getCurrentLocation() { return currentLocation; }
    public void setCurrentLocation(String currentLocation) { this.currentLocation = currentLocation; }

    public String getEmployeeName() { return employeeName; }
    public void setEmployeeName(String employeeName) { this.employeeName = employeeName; }

    public String getProblemType() { return problemType; }
    public void setProblemType(String problemType) { this.problemType = problemType; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; } // ✅ critical
}