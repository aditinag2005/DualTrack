package com.example.doublebarcodetracking;

public class WorkModel {

    String date;
    String employeeEmail;
    String shift;
    String machineName;
    String deskAssigned;
    String deadline;
    String status;
    boolean updated;

    // ⭐ REQUIRED EMPTY CONSTRUCTOR FOR FIREBASE
    public WorkModel() {
    }

    // ⭐ FULL CONSTRUCTOR
    public WorkModel(String date, String employeeEmail, String shift,
                     String machineName, String deskAssigned,
                     String deadline, String status, boolean updated) {

        this.date = date;
        this.employeeEmail = employeeEmail;
        this.shift = shift;
        this.machineName = machineName;
        this.deskAssigned = deskAssigned;
        this.deadline = deadline;
        this.status = status;
        this.updated = updated;
    }

    public String getDate() {
        return date;
    }

    public String getEmployeeEmail() {
        return employeeEmail;
    }

    public String getShift() {
        return shift;
    }

    public String getMachineName() {
        return machineName;
    }

    public String getDeskAssigned() {
        return deskAssigned;
    }

    public String getDeadline() {
        return deadline;
    }

    public String getStatus() {
        return status;
    }

    public boolean isUpdated() {
        return updated;
    }

    public void setUpdated(boolean updated) {
        this.updated = updated;
    }
}