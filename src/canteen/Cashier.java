package canteen;

public class Cashier {
    private String cashierID, name, shift, password;

    public Cashier(String cashierID, String name, String shift, String password) {
        this.cashierID = cashierID;
        this.name = name;
        this.shift = shift;
        this.password = password;
    }

    public boolean login(String id, String pass) {
        return cashierID.equals(id) && password.equals(pass);
    }

    public String getCashierID() { return cashierID; }
    public String getName()      { return name; }
    public String getShift()     { return shift; }
}