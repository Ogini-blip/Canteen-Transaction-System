package canteen;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class DailySalesReport {
    private String reportDate;
    private double totalSales;
    private ArrayList<Transaction> transactions;

    public DailySalesReport() {
        this.reportDate = LocalDate.now()
            .format(DateTimeFormatter.ofPattern("MMM dd, yyyy"));
        this.totalSales = 0;
        this.transactions = new ArrayList<>();
    }

    public void addTransaction(Transaction t) {
        transactions.add(t);
        totalSales += t.getTotalAmount();
    }

    public double calculateTotal() {
        totalSales = 0;
        for (Transaction t : transactions) totalSales += t.getTotalAmount();
        return totalSales;
    }

    /** RECALCULATES TOTALS - CALL BEFORE READING GET TOTALSALES(). */
    public void showReport() { calculateTotal(); }

    public String getReportDate()                    { return reportDate; }
    public double getTotalSales()                    { return totalSales; }
    public ArrayList<Transaction> getTransactions()  { return transactions; }
}