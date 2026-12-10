package kedaipintar.data;

import kedaipintar.exceptions.*;
import kedaipintar.model.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * THE ONE CLASS THE GUI TALKS TO (the "backend").
 * It holds all the managers, checks the business rules, and saves to file after every change.
 * The screens never touch the arrays or the files directly - every button calls a Shop method.
 * Explained in the video by: Arisya (how the GUI connects) and Tayasir
 */
public class Shop {
    private final Inventory inventory = new Inventory();
    private final SalesBook salesBook = new SalesBook();
    private final ExpenseBook expenseBook = new ExpenseBook();
    private final UserManager userManager = new UserManager();
    private User currentUser;

    /** Called once by Main when the program starts: restores everything from the .txt files. */
    public void loadAll() {
        FileManager.loadUsers(userManager);
        FileManager.loadProducts(inventory);
        FileManager.loadSales(salesBook);
        FileManager.loadExpenses(expenseBook);
        if (userManager.getCount() == 0) {             // first run ever: create a default owner
            try {
                userManager.addUser(new Owner("owner", "owner123", "Shop Owner"));
                FileManager.saveUsers(userManager);
            } catch (InvalidInputException e) { /* cannot happen on an empty list */ }
        }
    }

    public User login(String username, String password) throws LoginFailedException {
        currentUser = userManager.login(username, password);
        return currentUser;
    }

    public void logout() {
        currentUser = null;
    }

    // ------------------------------------------------------------------ selling

    /** Sells qty of a product: Inventory checks the rules, then the Sale is recorded and both files saved. */
    public Sale sell(String productId, int qty)
            throws InvalidInputException, ProductNotFoundException,
                   ExpiredProductException, InsufficientStockException {
        Product p = inventory.reduceStock(productId, qty);
        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        String cashier = currentUser == null ? "system" : currentUser.getUsername();
        Sale s = new Sale(salesBook.nextId(), now, p.getId(), p.getName(), qty,
                qty * p.getSellPrice(), qty * p.getProfitPerUnit(), cashier);
        salesBook.addSale(s);
        FileManager.saveProducts(inventory);
        FileManager.saveSales(salesBook);
        return s;
    }

    // ------------------------------------------------------------------ products

    /**
     * Builds and adds a product from the form fields. expiryText is only used for perishables.
     * Every field is checked by InputValidator -> InvalidInputException with a clear message.
     */
    public Product addProduct(boolean perishable, String name, String category, String costText,
                              String priceText, String qtyText, String lowText, String expiryText)
            throws InvalidInputException {
        String n = InputValidator.text(name, "Name");
        String c = InputValidator.text(category, "Category");
        double cost = InputValidator.money(costText, "Cost price");
        double price = InputValidator.money(priceText, "Sell price");
        int qty = InputValidator.wholeNumber(qtyText, "Quantity", 0);
        int low = InputValidator.wholeNumber(lowText, "Low-stock level", 0);
        if (price < cost) throw new InvalidInputException("Sell price cannot be lower than cost price.");

        Product p;
        if (perishable) {
            p = new PerishableProduct(inventory.nextId(), n, c, cost, price, qty, low,
                    InputValidator.date(expiryText, "Expiry date"));
        } else {
            p = new PackagedProduct(inventory.nextId(), n, c, cost, price, qty, low);
        }
        inventory.addProduct(p);
        FileManager.saveProducts(inventory);
        return p;
    }

    /** Edits an existing product (same checks as adding). */
    public void updateProduct(String id, String name, String category, String costText, String priceText,
                              String qtyText, String lowText, String expiryText)
            throws InvalidInputException, ProductNotFoundException {
        Product p = inventory.findById(id);
        String n = InputValidator.text(name, "Name");
        String c = InputValidator.text(category, "Category");
        double cost = InputValidator.money(costText, "Cost price");
        double price = InputValidator.money(priceText, "Sell price");
        int qty = InputValidator.wholeNumber(qtyText, "Quantity", 0);
        int low = InputValidator.wholeNumber(lowText, "Low-stock level", 0);
        if (price < cost) throw new InvalidInputException("Sell price cannot be lower than cost price.");
        if (p instanceof PerishableProduct) {
            ((PerishableProduct) p).setExpiryDate(InputValidator.date(expiryText, "Expiry date"));
        }
        p.setName(n); p.setCategory(c); p.setCostPrice(cost); p.setSellPrice(price);
        p.setQuantity(qty); p.setLowStockLevel(low);
        FileManager.saveProducts(inventory);
    }

    public void deleteProduct(String id) throws ProductNotFoundException {
        inventory.deleteProduct(id);
        FileManager.saveProducts(inventory);
    }

    // ------------------------------------------------------------------ expenses

    public Expense addExpense(String category, String description, String amountText) throws InvalidInputException {
        String cat = InputValidator.text(category, "Category");
        String desc = InputValidator.text(description, "Description");
        double amount = InputValidator.money(amountText, "Amount");
        Expense e = new Expense(expenseBook.nextId(), today(), cat, desc, amount);
        expenseBook.addExpense(e);
        FileManager.saveExpenses(expenseBook);
        return e;
    }

    // ------------------------------------------------------------------ numbers for the dashboard

    public double todaySales()  { return salesBook.totalSales(today(), today()); }
    public double todayProfit() { return salesBook.totalProfit(today(), today()); }
    public int todaySaleCount() { return salesBook.countSales(today(), today()); }

    /** Gross profit minus expenses for the last 7 days. */
    public double weeklyNetProfit() {
        String from = weekStart();
        return salesBook.totalProfit(from, today()) - expenseBook.totalExpenses(from, today());
    }

    public static String today() { return LocalDate.now().toString(); }
    public static String weekStart() { return LocalDate.now().minusDays(6).toString(); }

    public Inventory getInventory() { return inventory; }
    public SalesBook getSalesBook() { return salesBook; }
    public ExpenseBook getExpenseBook() { return expenseBook; }
    public UserManager getUserManager() { return userManager; }
    public User getCurrentUser() { return currentUser; }
}
