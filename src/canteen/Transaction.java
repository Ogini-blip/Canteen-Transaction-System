package canteen;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class Transaction {
    private String transactionID, dateTime, cashierID;
    private ArrayList<FoodItem> itemsOrdered;
    private double totalAmount;

    public Transaction(String transactionID, String cashierID) {
        this.transactionID = transactionID;
        this.cashierID = cashierID;
        this.dateTime = LocalDateTime.now()
            .format(DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm"));
        this.itemsOrdered = new ArrayList<>();
        this.totalAmount = 0;
    }

    public void addItem(FoodItem item) {
        itemsOrdered.add(item);
        totalAmount += item.getPrice();
    }

    public String generateReceipt() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== TIP MANILA CANTEEN ===\n");
        sb.append("Date: ").append(dateTime).append("\n");
        sb.append("Cashier ID: ").append(cashierID).append("\n");
        sb.append("TXN: ").append(transactionID).append("\n");
        sb.append("--------------------------\n");
        for (FoodItem f : itemsOrdered)
            sb.append(String.format("%-18s P%.0f%n", f.getName(), f.getPrice()));
        sb.append("--------------------------\n");
        sb.append(String.format("TOTAL:             P%.0f%n", totalAmount));
        sb.append("==========================\n");
        sb.append("     Thank you! Come again!");
        return sb.toString();
    }

    public String getTransactionID()            { return transactionID; }
    public double getTotalAmount()              { return totalAmount; }
    public String getDateTime()                 { return dateTime; }
    public ArrayList<FoodItem> getItemsOrdered(){ return itemsOrdered; }
}