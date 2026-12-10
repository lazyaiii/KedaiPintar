package kedaipintar;

import kedaipintar.ai.AdvisorService;
import kedaipintar.ai.RuleAdvisor;
import kedaipintar.data.*;
import kedaipintar.exceptions.*;
import kedaipintar.model.*;

import java.io.IOException;
import java.util.Scanner;

/**
 * Text-mode version of KedaiPintar: a menu in the terminal that reads input with Scanner.
 * It uses the same Shop backend as the window version, so the rules, files and AI are the same.
 * Owner sees every option; Cashier only sees selling and stock.
 * Explained in the video by: Arisya
 */
public class TextMenu {
    private final Shop shop;
    private final Scanner in;

    public TextMenu(Shop shop, Scanner in) {
        this.shop = shop;
        this.in = in;
    }

    /** Login (3 tries), then the menu for that user's role. */
    public void run() {
        System.out.println();
        System.out.println("=== KedaiPintar (text mode) ===");
        User user = null;
        while (user == null) {
            System.out.print("Username: ");
            String name = in.nextLine().trim();
            System.out.print("Password: ");
            String pass = in.nextLine().trim();
            try {
                user = shop.login(name, pass);
            } catch (LoginFailedException e) {
                System.out.println("Error: " + e.getMessage());
                if (e.getMessage().startsWith("Locked") || e.getMessage().contains("LOCKED")) return;
            }
        }
        System.out.println("Welcome, " + user.getName() + " (" + user.getRole() + ")");
        boolean owner = user instanceof Owner;

        int choice = -1;
        while (choice != 0) {
            printMenu(owner);
            choice = readChoice();
            switch (choice) {
                case 1: listProducts(); break;
                case 2: searchProducts(); break;
                case 3: sell(); break;
                case 4: showAttention(); break;
                case 5: if (owner) addExpense(); else invalid(); break;
                case 6: if (owner) report(false); else invalid(); break;
                case 7: if (owner) report(true); else invalid(); break;
                case 8: if (owner) aiBriefing(); else invalid(); break;
                case 9: if (owner) aiPromo(); else invalid(); break;
                case 0: System.out.println("Logged out. Bye!"); break;
                default: invalid();
            }
        }
        shop.logout();
    }

    private void printMenu(boolean owner) {
        System.out.println();
        System.out.println("---------- MENU ----------");
        System.out.println("1. List all products");
        System.out.println("2. Search products");
        System.out.println("3. Sell");
        System.out.println("4. Items that need attention");
        if (owner) {
            System.out.println("5. Add an expense");
            System.out.println("6. Daily report (saved to file)");
            System.out.println("7. Weekly report (saved to file)");
            System.out.println("8. AI morning briefing");
            System.out.println("9. AI promo post");
        }
        System.out.println("0. Log out");
        System.out.print("Choose: ");
    }

    /** Reads a menu number; letters give -1 instead of crashing. */
    private int readChoice() {
        String line = in.nextLine().trim();
        try {
            return Integer.parseInt(line);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private void invalid() {
        System.out.println("Please type one of the numbers in the menu.");
    }

    private void printTable(Product[] list) {
        System.out.printf("%-6s %-26s %-11s %9s %6s%n", "ID", "Product", "Type", "Price RM", "Stock");
        for (int i = 0; i < list.length; i++) {
            Product p = list[i];
            System.out.printf("%-6s %-26s %-11s %9.2f %6d%n", p.getId(), p.getName(), p.getTypeLabel(), p.getSellPrice(), p.getQuantity());
        }
    }

    private void listProducts() {
        printTable(shop.getInventory().getAll());
    }

    private void searchProducts() {
        System.out.print("Keyword: ");
        try {
            printTable(shop.getInventory().search(in.nextLine()));
        } catch (ProductNotFoundException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void sell() {
        System.out.print("Product ID: ");
        String id = in.nextLine().trim();
        System.out.print("Quantity: ");
        String qtyText = in.nextLine();
        try {
            int qty = InputValidator.wholeNumber(qtyText, "Quantity", 1);
            Sale s = shop.sell(id, qty);
            System.out.printf("Sold %d x %s = RM %.2f (sale %s, saved)%n", s.getQuantity(), s.getProductName(), s.getTotal(), s.getSaleId());
        } catch (InvalidInputException | ProductNotFoundException | ExpiredProductException | InsufficientStockException e) {
            System.out.println("Error: " + e.getMessage());     // each rule has its own exception
        }
    }

    /** Polymorphism: every product answers isAtRisk() in its own way. */
    private void showAttention() {
        Product[] risky = shop.getInventory().getAtRiskProducts();
        if (risky.length == 0) {
            System.out.println("Nothing needs attention today.");
            return;
        }
        for (int i = 0; i < risky.length; i++) {
            Product p = risky[i];
            String tip = p.suggestDiscountPercent() > 0 ? "  -> try " + (int) p.suggestDiscountPercent() + "% off" : "";
            System.out.println("- " + p.getName() + ": " + p.getRiskReason() + tip);
        }
    }

    private void addExpense() {
        String[] cats = ExpenseBook.CATEGORIES;
        for (int i = 0; i < cats.length; i++) System.out.println((i + 1) + ". " + cats[i]);
        System.out.print("Category number: ");
        int c = readChoice();
        if (c < 1 || c > cats.length) {
            System.out.println("Error: please choose a number from 1 to " + cats.length + ".");
            return;
        }
        System.out.print("Description: ");
        String desc = in.nextLine();
        System.out.print("Amount RM: ");
        String amount = in.nextLine();
        try {
            Expense e = shop.addExpense(cats[c - 1], desc, amount);
            System.out.printf("Saved: %s RM %.2f%n", e.getCategory(), e.getAmount());
        } catch (InvalidInputException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void report(boolean weekly) {
        String date = Shop.today();
        String text = weekly
                ? ReportGenerator.buildWeeklyReport(date, shop.getSalesBook(), shop.getExpenseBook(), shop.getInventory())
                : ReportGenerator.buildDailyReport(date, shop.getSalesBook(), shop.getInventory());
        System.out.println(text);
        try {
            String path = ReportGenerator.saveReport((weekly ? "weekly_" : "daily_") + date, text);
            System.out.println("Report saved to " + path);
        } catch (IOException e) {
            System.out.println("Error: could not save the report: " + e.getMessage());
        }
    }

    /** AI with fallback: if AIServiceException is thrown, show the basic tips instead. */
    private void aiBriefing() {
        System.out.println("Asking the AI... (this can take a few seconds)");
        try {
            System.out.println(new AdvisorService(shop).morningBriefing());
        } catch (AIServiceException e) {
            System.out.println("(" + e.getMessage() + ")");
            System.out.println(RuleAdvisor.basicTips(shop));
        }
    }

    private void aiPromo() {
        System.out.print("Product ID for the promo: ");
        try {
            Product p = shop.getInventory().findById(in.nextLine());
            System.out.println("Asking the AI...");
            System.out.println(new AdvisorService(shop).promoPost(p));
        } catch (ProductNotFoundException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (AIServiceException e) {
            System.out.println("AI is offline right now (" + e.getMessage() + "). Everything else still works.");
        }
    }
}
