package com.blooddonor.app;

import com.blooddonor.model.Donor;

// Interface with abstract, default, static, and private methods
public interface SearchStrategy {
    Donor[] search(Donor[] donors, int count, String requiredGroup);
    String getName();

    default void printSummary(String group, int found) {
        System.out.println(formatLog(getName(), group, found));
    }

    static boolean isNotEmpty(String s) {
        return s != null && !s.trim().isEmpty();
    }

    private String formatLog(String name, String group, int found) {
        return "[Search] " + name + " | Needed: " + group + " | Found: " + found;
    }
}

class ExactMatchSearch implements SearchStrategy {
    @Override
    public Donor[] search(Donor[] donors, int count, String requiredGroup) {
        Donor[] temp = new Donor[count];
        int n = 0;
        for (int i = 0; i < count; i++) {
            Donor d = donors[i];
            if (!"Available".equalsIgnoreCase(d.getStatus())) continue;
            if (d.getBloodGroup().equalsIgnoreCase(requiredGroup)) temp[n++] = d;
        }
        return BloodBank.trimArray(temp, n);
    }

    @Override
    public String getName() { return "Exact Match"; }
}

class CompatibleSearch implements SearchStrategy {
    @Override
    public Donor[] search(Donor[] donors, int count, String requiredGroup) {
        Donor[] temp = new Donor[count];
        int n = 0;
        for (int i = 0; i < count; i++) {
            Donor d = donors[i];
            if (!"Available".equalsIgnoreCase(d.getStatus())) continue;
            if (BloodBank.isCompatible(d.getBloodGroup(), requiredGroup)) temp[n++] = d;
        }
        Donor[] result = BloodBank.trimArray(temp, n);
        // Sort: exact match (priority 1) before compatible match (priority 2)
        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - i - 1; j++) {
                int p1 = BloodBank.getPriority(result[j].getBloodGroup(), requiredGroup);
                int p2 = BloodBank.getPriority(result[j + 1].getBloodGroup(), requiredGroup);
                if (p1 > p2) {
                    Donor t = result[j]; result[j] = result[j + 1]; result[j + 1] = t;
                }
            }
        }
        return result;
    }

    @Override
    public String getName() { return "Compatible Priority Match"; }
}
