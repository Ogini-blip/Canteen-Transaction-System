package canteen;

import java.time.LocalDate;
import java.util.ArrayList;

public class Menu {
    private String menuID, lastUpdated;
    private ArrayList<FoodItem> items;

    public Menu(String menuID) {
        this.menuID = menuID;
        this.items = new ArrayList<>();
        this.lastUpdated = LocalDate.now().toString();
    }

    public void addItem(FoodItem item) {
        items.add(item);
        lastUpdated = LocalDate.now().toString();
    }

    public void removeItem(FoodItem item) { items.remove(item); }

    public ArrayList<FoodItem> displayMenu() { return items; }

    public String getLastUpdated() { return lastUpdated; }
}