package com.example.electricitybillcalculator;

// Bill class to store electricity bill information
public class Bill {

    // Declare variables
    private int id;
    private String month;
    private int units;
    private double totalCharges;
    private double rebatePercentage;
    private double rebateAmount;
    private double finalCost;

    // Default constructor
    public Bill() {
    }

    // Normal Constructor to initialise bill information
    public Bill(int id, String month, int units, double totalCharges, double rebatePercentage, double rebateAmount, double finalCost) {

        this.id = id;
        this.month = month;
        this.units = units;
        this.totalCharges = totalCharges;
        this.rebatePercentage = rebatePercentage;
        this.rebateAmount = rebateAmount;
        this.finalCost = finalCost;
    }

    // Getter and setter
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getMonth() {
        return month;
    }

    public void setMonth(String month) {
        this.month = month;
    }

    public int getUnits() {
        return units;
    }

    public void setUnits(int units) {
        this.units = units;
    }

    public double getTotalCharges() {
        return totalCharges;
    }

    public void setTotalCharges(double totalCharges) {
        this.totalCharges = totalCharges;
    }

    public double getRebatePercentage() {
        return rebatePercentage;
    }

    public void setRebatePercentage(double rebatePercentage) {
        this.rebatePercentage = rebatePercentage;
    }

    public double getRebateAmount() {
        return rebateAmount;
    }

    public void setRebateAmount(double rebateAmount) {
        this.rebateAmount = rebateAmount;
    }

    public double getFinalCost() {
        return finalCost;
    }

    public void setFinalCost(double finalCost) {
        this.finalCost = finalCost;
    }
}
