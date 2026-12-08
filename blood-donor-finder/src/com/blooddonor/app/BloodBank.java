package com.blooddonor.app;

import com.blooddonor.model.Donor;
import com.blooddonor.model.InvalidDonorException;
import java.io.*;

// Manages Donor[] array, compatibility rules, overloaded search, and CSV file storage
public class BloodBank {
    private static final String FILE_PATH = "data" + File.separator + "donors.csv";
    private Donor[] donors = new Donor[20];
    private int count = 0;
    private int nextId = 101;

    public BloodBank() {
        File dir = new File("data");
        if (!dir.exists()) dir.mkdirs();
        if (!loadFromFile()) {
            loadSampleData();
            saveToFile();
        }
    }

    private void loadSampleData() {
        try {
            addSample("Aarav Sharma", 24, "9876543210", "Bengaluru", "O-", "Available");
            addSample("Priya Nair", 21, "9845012345", "Bengaluru", "A+", "Available");
            addSample("Rohan Verma", 28, "9900112233", "Mysuru", "B+", "Available");
            addSample("Sneha Reddy", 23, "9740055667", "Bengaluru", "O+", "Recently Donated");
            addSample("Karthik Rao", 30, "9880099887", "Hubballi", "AB+", "Available");
            addSample("Ananya Gupta", 26, "9611223344", "Bengaluru", "A-", "Available");
        } catch (InvalidDonorException ignored) {}
    }

    private void addSample(String name, int age, String phone, String city, String bg, String status)
            throws InvalidDonorException {
        donors[count++] = new Donor("D" + (nextId++), name, age, phone, city, bg, status);
    }

    public synchronized Donor addDonor(String name, int age, String phone, String city, String bg)
            throws InvalidDonorException {
        if (count >= donors.length) {
            Donor[] bigger = new Donor[donors.length * 2];
            System.arraycopy(donors, 0, bigger, 0, count);
            donors = bigger;
        }
        Donor d = new Donor("D" + (nextId++), name, age, phone, city, bg, "Available");
        donors[count++] = d;
        saveToFile();
        return d;
    }

    public synchronized boolean updateStatus(String id, String newStatus) {
        Donor d = findById(id);
        if (d == null) return false;
        d.setStatus(newStatus);
        saveToFile();
        return true;
    }

    public Donor findById(String id) {
        for (int i = 0; i < count; i++) {
            if (donors[i].getId().equalsIgnoreCase(id.trim())) return donors[i];
        }
        return null;
    }

    public Donor[] getAllDonors() { return trimArray(donors, count); }

    // Method Overloading #1: Search all cities
    public Donor[] searchDonors(String bloodGroup, SearchStrategy strategy) {
        Donor[] matches = strategy.search(donors, count, bloodGroup);
        strategy.printSummary(bloodGroup, matches.length);
        return matches;
    }

    // Method Overloading #2: Filter by city
    public Donor[] searchDonors(String bloodGroup, String city, SearchStrategy strategy) {
        Donor[] all = strategy.search(donors, count, bloodGroup);
        Donor[] temp = new Donor[all.length];
        int n = 0;
        for (Donor d : all) {
            if (d.getCity().equalsIgnoreCase(city.trim())) temp[n++] = d;
        }
        Donor[] res = trimArray(temp, n);
        strategy.printSummary(bloodGroup + " in " + city, res.length);
        return res;
    }

    public static boolean isCompatible(String donorBg, String reqBg) {
        String d = donorBg.toUpperCase(), r = reqBg.toUpperCase();
        if (d.equals("O-") || r.equals("AB+")) return true;
        return switch (r) {
            case "O+" -> d.equals("O+") || d.equals("O-");
            case "O-" -> d.equals("O-");
            case "A+" -> d.equals("A+") || d.equals("A-") || d.equals("O+") || d.equals("O-");
            case "A-" -> d.equals("A-") || d.equals("O-");
            case "B+" -> d.equals("B+") || d.equals("B-") || d.equals("O+") || d.equals("O-");
            case "B-" -> d.equals("B-") || d.equals("O-");
            case "AB-" -> d.equals("AB-") || d.equals("A-") || d.equals("B-") || d.equals("O-");
            default -> false;
        };
    }

    public static int getPriority(String donorBg, String reqBg) {
        return donorBg.equalsIgnoreCase(reqBg) ? 1 : 2;
    }

    public static Donor[] trimArray(Donor[] arr, int size) {
        Donor[] out = new Donor[size];
        System.arraycopy(arr, 0, out, 0, size);
        return out;
    }

    private void saveToFile() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(FILE_PATH))) {
            bw.write("id,name,age,phone,city,bloodGroup,status\n");
            for (int i = 0; i < count; i++) {
                Donor d = donors[i];
                bw.write(d.getId() + "," + d.getName().replace(",", ";") + "," + d.getAge() + ","
                        + d.getPhone() + "," + d.getCity().replace(",", ";") + ","
                        + d.getBloodGroup() + "," + d.getStatus() + "\n");
            }
        } catch (IOException e) {
            System.out.println("[Warn] Could not save file: " + e.getMessage());
        }
    }

    private boolean loadFromFile() {
        File f = new File(FILE_PATH);
        if (!f.exists()) return false;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            br.readLine(); // skip header
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] p = line.split(",", -1);
                if (p.length < 7) continue;
                donors[count++] = new Donor(p[0], p[1], Integer.parseInt(p[2]), p[3], p[4], p[5], p[6]);
                int num = Integer.parseInt(p[0].substring(1));
                if (num >= nextId) nextId = num + 1;
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
