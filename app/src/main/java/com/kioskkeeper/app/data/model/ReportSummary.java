package com.kioskkeeper.app.data.model;

public class ReportSummary {

    private double totalSales;
    private double totalPurchases;
    private double grossProfit;
    private double totalDebt;

    public ReportSummary(double totalSales, double totalPurchases, double grossProfit, double totalDebt) {
        this.totalSales = totalSales;
        this.totalPurchases = totalPurchases;
        this.grossProfit = grossProfit;
        this.totalDebt = totalDebt;
    }

    public double getTotalSales() {
        return totalSales;
    }

    public double getTotalPurchases() {
        return totalPurchases;
    }

    public double getGrossProfit() {
        return grossProfit;
    }

    public double getTotalDebt() {
        return totalDebt;
    }
}
