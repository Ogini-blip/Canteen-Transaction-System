package canteen;

import java.util.ArrayList;

/**
 * CanteenController
 *
 * Contains all business logic for the canteen system:
 *   - Authentication
 *   - Menu management
 *   - Order management
 *   - Checkout / transaction creation
 *   - Sales reporting
 *
 */
public class CanteenController {

    //DATA
    private final Menu menu = new Menu("MENU-001");
    private final DailySalesReport salesReport = new DailySalesReport();
    private final ArrayList<FoodItem> orderItems = new ArrayList<>();

    private final Cashier[] cashiers = {
        new Cashier("ADMIN001", "Admin",           "All Day",   "admin123"),
        new Cashier("CSH001",   "Juan dela Cruz",  "Morning",   "cashier1"),
        new Cashier("CSH002",   "Maria Santos",    "Afternoon", "cashier2")
    };

    private Cashier loggedInCashier = null;
    private int txnCounter = 1;

    //CONTRUCTOR

    public CanteenController() {
        initMenu();
    }

    private void initMenu() {
        menu.addItem(new FoodItem("F001", "Rice Meal",  35, "Meal"));
        menu.addItem(new FoodItem("F002", "Burger",     45, "Snack"));
        menu.addItem(new FoodItem("F003", "Spaghetti",  40, "Meal"));
        menu.addItem(new FoodItem("F004", "Hotdog",     25, "Snack"));
        menu.addItem(new FoodItem("F005", "Lumpia",     15, "Snack"));
        menu.addItem(new FoodItem("F006", "Juice",      20, "Drink"));
        menu.addItem(new FoodItem("F007", "Fries",      30, "Snack"));
        menu.addItem(new FoodItem("F008", "Water",      10, "Drink"));
    }

    // AUTHENTICATION

    /**
     * Attempts to log in using the given credentials.
     * @return true if login succeeded, false otherwise.
     */
    public boolean login(String id, String password) {
        for (Cashier c : cashiers) {
            if (c.login(id, password)) {
                loggedInCashier = c;
                return true;
            }
        }
        return false;
    }

    public void logout() {
        loggedInCashier = null;
        orderItems.clear();
    }

    public Cashier getLoggedInCashier() { return loggedInCashier; }

    public boolean isAdmin() {
        return loggedInCashier != null
            && loggedInCashier.getCashierID().equals("ADMIN001");
    }

    //MENU TAB 

    public ArrayList<FoodItem> getMenuItems() {
        return menu.displayMenu();
    }

    //ORDER MANAGEMENT

    public void addToOrder(FoodItem item) {
        orderItems.add(item);
    }

    public void removeFromOrder(int index) {
        if (index >= 0 && index < orderItems.size())
            orderItems.remove(index);
    }

    public void clearOrder() {
        orderItems.clear();
    }

    public ArrayList<FoodItem> getOrderItems() {
        return orderItems;
    }

    public double getOrderTotal() {
        return orderItems.stream().mapToDouble(FoodItem::getPrice).sum();
    }

    public boolean isOrderEmpty() {
        return orderItems.isEmpty();
    }

    // CHECKOUT

    /**
     * Creates a Transaction from the current order, records it in the daily
     * sales report, and clears the order.
     *
     * return the completed Transaction (caller can display the receipt)
     * throws IllegalStateException if the order is empty
     */
    public Transaction checkout() {
        if (isOrderEmpty())
            throw new IllegalStateException("Cannot checkout with an empty order.");

        String txnID = String.format("TXN-%03d", txnCounter++);
        Transaction txn = new Transaction(txnID, loggedInCashier.getCashierID());
        for (FoodItem fi : orderItems) txn.addItem(fi);

        salesReport.addTransaction(txn);
        orderItems.clear();
        return txn;
    }

    // SALES REPORT

    public DailySalesReport getSalesReport() {
        salesReport.showReport(); //  RECALCULATE TOTAL REPORTS
        return salesReport;
    }
}