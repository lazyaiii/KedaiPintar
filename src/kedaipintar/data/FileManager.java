package kedaipintar.data;

import kedaipintar.exceptions.InvalidInputException;
import kedaipintar.model.*;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

/**
 * Reads and writes every .txt data file. One line = one object, fields split by commas.
 *  - load...() is called once when the program starts (Shop.loadAll)
 *  - save...() is called after EVERY change, so nothing is lost if the app closes
 * A missing file is not an error: we simply start with an empty list.
 * A broken line is skipped (and printed) instead of crashing the program.
 * Explained in the video by: Salwana
 */
public class FileManager {
    public static final String DATA_DIR      = "data/";
    public static final String USERS_FILE    = DATA_DIR + "users.txt";
    public static final String PRODUCTS_FILE = DATA_DIR + "products.txt";
    public static final String SALES_FILE    = DATA_DIR + "sales.txt";
    public static final String EXPENSES_FILE = DATA_DIR + "expenses.txt";
    public static final String REPORTS_DIR   = DATA_DIR + "reports/";

    // =============== helpers used by every load / save ===============

    /** Opens a file for reading, or returns null if it does not exist yet. */
    private static BufferedReader open(String path) throws IOException {
        File f = new File(path);
        if (!f.exists()) return null;
        return new BufferedReader(new InputStreamReader(new FileInputStream(f), StandardCharsets.UTF_8));
    }

    /** Opens a file for writing (replaces the old content). Creates the data folder if needed. */
    private static PrintWriter create(String path) throws IOException {
        File f = new File(path);
        if (f.getParentFile() != null) f.getParentFile().mkdirs();
        return new PrintWriter(new OutputStreamWriter(new FileOutputStream(f), StandardCharsets.UTF_8));
    }

    private static boolean skip(String line) {
        return line.trim().isEmpty() || line.startsWith("#");
    }

    // =============== PRODUCTS ===============
    // PER,id,name,category,cost,price,qty,lowLevel,expiryDate
    // PKG,id,name,category,cost,price,qty,lowLevel

    public static void loadProducts(Inventory inv) {
        try (BufferedReader br = open(PRODUCTS_FILE)) {
            if (br == null) return;
            String line;
            while ((line = br.readLine()) != null) {
                if (skip(line)) continue;
                String[] p = line.trim().split(",");
                try {
                    Product prod;
                    if (p[0].equals("PER")) {
                        prod = new PerishableProduct(p[1], p[2], p[3], Double.parseDouble(p[4]),
                                Double.parseDouble(p[5]), Integer.parseInt(p[6]), Integer.parseInt(p[7]),
                                LocalDate.parse(p[8]));
                    } else {
                        prod = new PackagedProduct(p[1], p[2], p[3], Double.parseDouble(p[4]),
                                Double.parseDouble(p[5]), Integer.parseInt(p[6]), Integer.parseInt(p[7]));
                    }
                    inv.addProduct(prod);
                } catch (InvalidInputException | RuntimeException e) {
                    System.out.println("Skipped bad line in products.txt: " + line);
                }
            }
        } catch (IOException e) {
            System.out.println("Could not read " + PRODUCTS_FILE + ": " + e.getMessage());
        }
    }

    public static void saveProducts(Inventory inv) {
        try (PrintWriter pw = create(PRODUCTS_FILE)) {
            Product[] all = inv.getAll();
            for (int i = 0; i < all.length; i++) {
                pw.println(all[i].toFileLine());     // polymorphism: PER and PKG write different lines
            }
        } catch (IOException e) {
            System.out.println("Could not save " + PRODUCTS_FILE + ": " + e.getMessage());
        }
    }

    // =============== USERS ===============
    // ROLE,username,password,name

    public static void loadUsers(UserManager um) {
        try (BufferedReader br = open(USERS_FILE)) {
            if (br == null) return;
            String line;
            while ((line = br.readLine()) != null) {
                if (skip(line)) continue;
                String[] p = line.trim().split(",");
                try {
                    User u = p[0].equals("OWNER") ? new Owner(p[1], p[2], p[3]) : new Cashier(p[1], p[2], p[3]);
                    um.addUser(u);
                } catch (InvalidInputException | RuntimeException e) {
                    System.out.println("Skipped bad line in users.txt: " + line);
                }
            }
        } catch (IOException e) {
            System.out.println("Could not read " + USERS_FILE + ": " + e.getMessage());
        }
    }

    public static void saveUsers(UserManager um) {
        try (PrintWriter pw = create(USERS_FILE)) {
            User[] all = um.getAll();
            for (int i = 0; i < all.length; i++) pw.println(all[i].toFileLine());
        } catch (IOException e) {
            System.out.println("Could not save " + USERS_FILE + ": " + e.getMessage());
        }
    }

    // =============== SALES ===============
    // saleId,dateTime,productId,productName,qty,total,profit,cashier

    public static void loadSales(SalesBook sb) {
        try (BufferedReader br = open(SALES_FILE)) {
            if (br == null) return;
            String line;
            while ((line = br.readLine()) != null) {
                if (skip(line)) continue;
                String[] p = line.trim().split(",");
                try {
                    sb.addSale(new Sale(p[0], p[1], p[2], p[3], Integer.parseInt(p[4]),
                            Double.parseDouble(p[5]), Double.parseDouble(p[6]), p[7]));
                } catch (RuntimeException e) {
                    System.out.println("Skipped bad line in sales.txt: " + line);
                }
            }
        } catch (IOException e) {
            System.out.println("Could not read " + SALES_FILE + ": " + e.getMessage());
        }
    }

    public static void saveSales(SalesBook sb) {
        try (PrintWriter pw = create(SALES_FILE)) {
            Sale[] all = sb.getAll();
            for (int i = 0; i < all.length; i++) pw.println(all[i].toFileLine());
        } catch (IOException e) {
            System.out.println("Could not save " + SALES_FILE + ": " + e.getMessage());
        }
    }

    // =============== EXPENSES ===============
    // id,date,category,description,amount

    public static void loadExpenses(ExpenseBook eb) {
        try (BufferedReader br = open(EXPENSES_FILE)) {
            if (br == null) return;
            String line;
            while ((line = br.readLine()) != null) {
                if (skip(line)) continue;
                String[] p = line.trim().split(",");
                try {
                    eb.addExpense(new Expense(p[0], p[1], p[2], p[3], Double.parseDouble(p[4])));
                } catch (InvalidInputException | RuntimeException e) {
                    System.out.println("Skipped bad line in expenses.txt: " + line);
                }
            }
        } catch (IOException e) {
            System.out.println("Could not read " + EXPENSES_FILE + ": " + e.getMessage());
        }
    }

    public static void saveExpenses(ExpenseBook eb) {
        try (PrintWriter pw = create(EXPENSES_FILE)) {
            Expense[] all = eb.getAll();
            for (int i = 0; i < all.length; i++) pw.println(all[i].toFileLine());
        } catch (IOException e) {
            System.out.println("Could not save " + EXPENSES_FILE + ": " + e.getMessage());
        }
    }

    /** Writes any text to a file (used by ReportGenerator). Creates the folder if missing. */
    public static void writeText(String path, String text) throws IOException {
        try (PrintWriter pw = create(path)) {
            pw.print(text);
        }
    }
}
