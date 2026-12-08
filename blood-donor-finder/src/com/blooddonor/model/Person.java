package com.blooddonor.model;

// Abstract parent class demonstrating Abstraction, Encapsulation, static, final, and this
public abstract class Person {
    public static final String COUNTRY = "India";
    private static int totalCount = 0;

    private final String id;
    protected String bloodGroup;
    private final String name;
    private int age;
    private String phone;
    private final String city;

    public Person(String id, String name, int age, String phone, String city, String bloodGroup)
            throws InvalidDonorException {
        this.id = id;
        this.name = name;
        this.age = validateAge(age);
        this.phone = validatePhone(phone);
        this.city = city;
        this.bloodGroup = validateBloodGroup(bloodGroup);
        totalCount++;
    }

    public abstract String getRole();
    public abstract void displayDetails();

    public static int getTotalCount() { return totalCount; }
    public String getId() { return id; }
    public String getName() { return name; }
    public int getAge() { return age; }
    public String getPhone() { return phone; }
    public String getCity() { return city; }
    public String getBloodGroup() { return bloodGroup; }

    public void setAge(int age) throws InvalidDonorException {
        this.age = validateAge(age);
    }

    private static int validateAge(int age) throws InvalidDonorException {
        if (age < 1 || age > 120) throw new InvalidDonorException("Age must be between 1 and 120.");
        return age;
    }

    public void setPhone(String phone) throws InvalidDonorException {
        this.phone = validatePhone(phone);
    }

    private static String validatePhone(String phone) throws InvalidDonorException {
        if (phone == null || phone.trim().length() < 10)
            throw new InvalidDonorException("Phone must be at least 10 digits.");
        return phone.trim();
    }

    public void setBloodGroup(String bg) throws InvalidDonorException {
        this.bloodGroup = validateBloodGroup(bg);
    }

    private static String validateBloodGroup(String bg) throws InvalidDonorException {
        String[] valid = {"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"};
        if (bg != null) {
            String clean = bg.toUpperCase().trim();
            for (String v : valid) {
                if (v.equals(clean)) {
                    return clean;
                }
            }
        }
        throw new InvalidDonorException("Invalid blood group: " + bg);
    }
}
