package com.blooddonor.app;

import com.blooddonor.model.*;
import java.util.Scanner;

// Simple Thread class for emergency donor alerts
class AlertThread extends Thread {
    private final Donor[] matches;
    private final String hospital;

    AlertThread(Donor[] matches, String hospital) {
        super("Emergency-Alert-Thread");
        this.matches = matches;
        this.hospital = hospital;
    }

    @Override
    public void run() {
        for (Donor d : matches) {
            System.out.println("  -> Alert sent to " + d.getName() + " (" + d.getBloodGroup()
                    + ") at " + d.getPhone() + " for " + hospital);
        }
    }
}

public class Main {
    private static final BloodBank bank = new BloodBank();
    private static final Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        String choice;
        do {
            System.out.println("\n=== EMERGENCY BLOOD DONOR FINDER ===");
            System.out.println("1. Register Donor\n2. Search Compatible Donors\n3. Update Status");
            System.out.println("4. View All Donors\n5. Emergency Request (Thread Demo)\n6. Exit");
            System.out.print("Choice: ");
            choice = sc.nextLine().trim();

            switch (choice) {
                case "1" -> registerDonor();
                case "2" -> searchDonors();
                case "3" -> updateStatus();
                case "4" -> printTable(bank.getAllDonors());
                case "5" -> emergencyRequest();
                case "6" -> System.out.println("Goodbye!");
                default -> System.out.println("Invalid choice.");
            }
        } while (!choice.equals("6"));
    }

    private static void registerDonor() {
        try {
            System.out.print("Name: "); String name = sc.nextLine();
            System.out.print("Age (18-65): "); int age = Integer.parseInt(sc.nextLine());
            System.out.print("Phone (10 digits): "); String phone = sc.nextLine();
            System.out.print("City: "); String city = sc.nextLine();
            System.out.print("Blood Group (e.g. O-, A+): "); String bg = sc.nextLine();

            Donor d = bank.addDonor(name, age, phone, city, bg);
            System.out.println("[Success] Registered! ID: " + d.getId());
        } catch (NumberFormatException e) {
            System.out.println("[Error] Age must be a number.");
        } catch (InvalidDonorException e) {
            System.out.println("[Error] " + e.getMessage());
        } finally {
            System.out.println("(Total Person objects: " + Person.getTotalCount() + ")");
        }
    }

    private static void searchDonors() {
        System.out.print("Required Blood Group: ");
        String bg = sc.nextLine().trim();
        if (!SearchStrategy.isNotEmpty(bg)) {
            System.out.println("[Error] Blood group cannot be empty.");
            return;
        }
        System.out.print("Mode (1 = Compatible Priority, 2 = Exact Match): ");
        SearchStrategy strategy = sc.nextLine().trim().equals("2")
                ? new ExactMatchSearch() : new CompatibleSearch();

        System.out.print("City (leave blank for all): ");
        String city = sc.nextLine().trim();

        Donor[] res = city.isEmpty()
                ? bank.searchDonors(bg, strategy)
                : bank.searchDonors(bg, city, strategy);
        printTable(res);
    }

    private static void updateStatus() {
        System.out.print("Enter Donor ID (e.g. D101): ");
        String id = sc.nextLine().trim();
        System.out.print("New Status (1 = Available, 2 = Recently Donated, 3 = Unavailable): ");
        String opt = sc.nextLine().trim();
        String status = opt.equals("2") ? "Recently Donated" : opt.equals("3") ? "Unavailable" : "Available";

        if (bank.updateStatus(id, status)) System.out.println("[Updated] Status set to " + status);
        else System.out.println("[Error] Donor ID not found.");
    }

    private static void emergencyRequest() {
        try {
            System.out.print("Patient Name: "); String name = sc.nextLine();
            System.out.print("Age: "); int age = Integer.parseInt(sc.nextLine());
            System.out.print("Phone: "); String phone = sc.nextLine();
            System.out.print("City: "); String city = sc.nextLine();
            System.out.print("Required Blood Group: "); String bg = sc.nextLine();
            System.out.print("Hospital: "); String hospital = sc.nextLine();

            Person patient = new Recipient("R1", name, age, phone, city, bg, hospital);
            System.out.println("\nRole: " + patient.getRole());
            patient.displayDetails();

            Donor[] matches = bank.searchDonors(bg, new CompatibleSearch());
            printTable(matches);

            if (matches.length > 0) {
                AlertThread t = new AlertThread(matches, hospital);
                t.setPriority(8);
                t.start();
                System.out.println("Alert thread running? " + t.isAlive());
                t.join();
                System.out.println("Alert thread finished. Alive? " + t.isAlive());
            }
        } catch (NumberFormatException e) {
            System.out.println("[Error] Age must be a number.");
        } catch (InvalidDonorException e) {
            System.out.println("[Error] " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("[Error] " + e.getMessage());
        }
    }

    private static void printTable(Donor[] list) {
        if (list.length == 0) { System.out.println("No donors found."); return; }
        System.out.println("+-------+------------------+-----+------+-------------+------------+------------------+");
        System.out.println("| ID    | Name             | Age | Grp  | City        | Phone      | Status           |");
        System.out.println("+-------+------------------+-----+------+-------------+------------+------------------+");
        for (Donor d : list) d.displayDetails();
        System.out.println("+-------+------------------+-----+------+-------------+------------+------------------+");
    }
}
