package com.blooddonor.model;

// Inheritance + Method Overriding (Donor extends Person)
public class Donor extends Person {
    private String status; // Available, Recently Donated, Unavailable

    public Donor(String id, String name, int age, String phone, String city, String bloodGroup, String status)
            throws InvalidDonorException {
        super(id, name, age, phone, city, bloodGroup);
        if (age < 18 || age > 65) throw new InvalidDonorException("Donor age must be 18 to 65.");
        this.status = status;
    }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String getRole() { return "Blood Donor"; }

    @Override
    public void displayDetails() {
        System.out.printf("| %-5s | %-16s | %-3d | %-4s | %-11s | %-10s | %-16s |%n",
                getId(), getName(), getAge(), bloodGroup, getCity(), getPhone(), status);
    }
}
