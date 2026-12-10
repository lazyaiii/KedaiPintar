package kedaipintar.model;

/**
 * A cashier / staff member. Can only use the POS and look at the Inventory.
 * Explained in the video by: Ainul
 */
public class Cashier extends User {
    public Cashier(String username, String password, String name) {
        super(username, password, name);
    }

    @Override
    public boolean canAccess(String screen) {
        // a cashier may only sell and look at the stock
        return screen.equals(Screens.POS) || screen.equals(Screens.INVENTORY);
    }

    @Override
    public String getRole() { return "CASHIER"; }
}
