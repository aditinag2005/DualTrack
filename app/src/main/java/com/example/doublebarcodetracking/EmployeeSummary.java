package com.example.doublebarcodetracking;

import java.util.List;

public class EmployeeSummary {

    String employeeId;
    List<String> productList;

    // Constructor
    public EmployeeSummary(String employeeId, List<String> productList) {
        this.employeeId = employeeId;
        this.productList = productList;
    }

    // Getter
    public String getEmployeeId() {
        return employeeId;
    }

    public List<String> getProductList() {
        return productList;
    }
}