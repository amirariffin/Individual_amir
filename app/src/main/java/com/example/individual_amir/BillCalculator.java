package com.example.individual_amir;

public class BillCalculator {
    public static double calculateTotalCharges(double units) {
        double total = 0.0;

        if (units <= 200) {
            total = units * 0.218;
        } else if (units <= 300) {
            total = (200 * 0.218) + ((units - 200) * 0.334);
        } else if (units <= 600) {
            total = (200 * 0.218) + (100 * 0.334) + ((units - 300) * 0.516);
        } else {
            total = (200 * 0.218) + (100 * 0.334) + (300 * 0.516) + ((units - 600) * 0.546);
        }
        return total;
    }

    public static double calculateFinalCost(double totalCharges, double rebatePercent) {
        double discount = totalCharges * (rebatePercent / 100.0);
        return totalCharges - discount;
    }
}
