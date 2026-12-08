package com.blooddonor.model;

// Inheritance + Method Overriding (Recipient extends Person)
public class Recipient extends Person {
    private final String hospital;

    public Recipient(String id, String name, int age, String phone, String city, String bloodGroup, String hospital)
            throws InvalidDonorException {
        super(id, name, age, phone, city, bloodGroup);
        this.hospital = hospital;
    }

    public String getHospital() { return hospital; }

    @Override
    public String getRole() { return "Blood Recipient"; }

    @Override
    public void displayDetails() {
        System.out.println("Recipient [" + getId() + "] " + getName() + " | Needs: " + bloodGroup
                + " | Hospital: " + hospital + " | City: " + getCity() + " | Phone: " + getPhone());
    }
}
