package com.example.doublebarcodetracking;

public class AssignedWorkModel {

    private String key;
    private String date;
    private String employeeEmail;
    private String shift;
    private String machineName;
    private String deskAssigned;
    private String deadline;
    private String status;

    private boolean updated;

    // Required empty constructor for Firebase
    public AssignedWorkModel() {}

    // Getter and Setter for Key
    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    // Getter and Setter for Date
    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    // Getter and Setter for Employee Email
    public String getEmployeeEmail() {
        return employeeEmail;
    }

    public void setEmployeeEmail(String employeeEmail) {
        this.employeeEmail = employeeEmail;
    }

    // Getter and Setter for Shift
    public String getShift() {
        return shift;
    }

    public void setShift(String shift) {
        this.shift = shift;
    }

    // Getter and Setter for Machine Name
    public String getMachineName() {
        return machineName;
    }

    public void setMachineName(String machine) {
        this.machineName = machine;
    }

    // Getter and Setter for Desk
    public String getDeskAssigned() {
        return deskAssigned;
    }

    public void setDeskAssigned(String desk) {
        this.deskAssigned = desk;
    }

    // Getter and Setter for Deadline
    public String getDeadline() {
        return deadline;
    }

    public void setDeadline(String deadline) {
        this.deadline = deadline;
    }

    // Getter and Setter for Status
    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    // ⭐ UPDATED FIELD GETTER
    public boolean isUpdated() {
        return updated;
    }

    // ⭐ UPDATED FIELD SETTER
    public void setUpdated(boolean updated) {
        this.updated = updated;
    }
}