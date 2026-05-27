package canteen;

import java.awt.Image;
import java.time.LocalDate;
import javax.swing.ImageIcon;

public class FoodItem {
    private String itemID, name, category;
    private double price;
    private boolean available;
    public ImageIcon image;

    public FoodItem(String itemID, String name, double price, String category) {
        this.itemID = itemID;
        this.name = name;
        this.price = price;
        this.category = category;
        this.available = true;
    }

    public String getDetails() {
        return name + " - ₱" + String.format("%.0f", price) + " [" + category + "]";
    }

    public void updatePrice(double p) { this.price = p; }

    public String getItemID()    { return itemID; }
    public String getName()      { return name; }
    public double getPrice()     { return price; }
    public String getCategory()  { return category; }
    public boolean isAvailable() { return available; }
}