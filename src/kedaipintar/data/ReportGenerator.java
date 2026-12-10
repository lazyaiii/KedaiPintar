package kedaipintar.data;

import kedaipintar.model.Product;
import kedaipintar.model.Sale;

import java.io.IOException;
import java.time.LocalDate;

/**
 * Builds plain-text reports and saves them in data/reports/.
 * Explained in the video by: Salwana
 */
public class ReportGenerator {
    private static final String LINE = "------------------------------------------------------------\n";

    /** Daily report: every sale that day, totals, and products that need attention. */
    public static String buildDailyReport(String date, SalesBook sb, Inventory inv) {
        StringBuilder r = new StringBuilder();
        r.append("KEDAIPINTAR DAILY REPORT - ").append(date).append("\n").append(LINE);

        Sale[] sales = sb.getSalesOn(date);
        r.append(String.format("%-7s %-6s %-26s %4s %10s%n", "Sale", "Time", "Product", "Qty", "Total(RM)"));
        for (int i = 0; i < sales.length; i++) {
            Sale s = sales[i];
            r.append(String.format("%-7s %-6s %-26s %4d %10.2f%n", s.getSaleId(), s.getDateTime().substring(11),
                    cut(s.getProductName(), 26), s.getQuantity(), s.getTotal()));
        }
        if (sales.length == 0) r.append("(no sales on this day)\n");
        r.append(LINE);
        r.append(String.format("Sales lines : %d%n", sales.length));
        r.append(String.format("Total sales : RM %.2f%n", sb.totalSales(date, date)));
        r.append(String.format("Profit      : RM %.2f%n", sb.totalProfit(date, date)));
        r.append(LINE);
        appendAtRisk(r, inv);
        return r.toString();
    }

    /** Weekly report for the 7 days ending on endDate: totals, expenses, net profit, top 3 products. */
    public static String buildWeeklyReport(String endDate, SalesBook sb, ExpenseBook eb, Inventory inv) {
        String start = LocalDate.parse(endDate).minusDays(6).toString();
        StringBuilder r = new StringBuilder();
        r.append("KEDAIPINTAR WEEKLY REPORT - ").append(start).append(" to ").append(endDate).append("\n").append(LINE);

        double sales = sb.totalSales(start, endDate);
        double gross = sb.totalProfit(start, endDate);
        double expenses = eb.totalExpenses(start, endDate);
        r.append(String.format("Total sales     : RM %9.2f%n", sales));
        r.append(String.format("Gross profit    : RM %9.2f%n", gross));
        r.append(String.format("Expenses        : RM %9.2f%n", expenses));
        r.append(String.format("NET PROFIT      : RM %9.2f%s%n", gross - expenses, gross - expenses < 0 ? "  (LOSS)" : ""));
        r.append(LINE);

        r.append("Expenses by category:\n");
        for (int i = 0; i < ExpenseBook.CATEGORIES.length; i++) {
            double amt = eb.totalForCategory(ExpenseBook.CATEGORIES[i], start, endDate);
            if (amt > 0) r.append(String.format("  %-12s RM %8.2f%n", ExpenseBook.CATEGORIES[i], amt));
        }
        r.append(LINE);

        // ---- top 3 products by units sold (selection sort on two parallel arrays) ----
        Product[] all = inv.getAll();
        int[] units = new int[all.length];
        for (int i = 0; i < all.length; i++) units[i] = sb.unitsSold(all[i].getId(), start, endDate);
        for (int i = 0; i < all.length - 1; i++) {
            int best = i;
            for (int j = i + 1; j < all.length; j++) {
                if (units[j] > units[best]) best = j;
            }
            int tu = units[i]; units[i] = units[best]; units[best] = tu;          // swap units
            Product tp = all[i]; all[i] = all[best]; all[best] = tp;              // swap products the same way
        }
        r.append("Top sellers this week:\n");
        for (int i = 0; i < all.length && i < 3; i++) {
            r.append(String.format("  %d. %-26s %4d units%n", i + 1, cut(all[i].getName(), 26), units[i]));
        }
        if (all.length > 0) {
            int last = all.length - 1;
            r.append(String.format("Slowest seller : %s (%d units)%n", all[last].getName(), units[last]));
        }
        r.append(LINE);
        appendAtRisk(r, inv);
        return r.toString();
    }

    private static void appendAtRisk(StringBuilder r, Inventory inv) {
        Product[] risky = inv.getAtRiskProducts();
        r.append("Needs attention (").append(risky.length).append("):\n");
        for (int i = 0; i < risky.length; i++) {
            r.append("  - ").append(risky[i].getName()).append(": ").append(risky[i].getRiskReason()).append("\n");
        }
        if (risky.length == 0) r.append("  Nothing - stock and expiry dates look fine.\n");
    }

    private static String cut(String s, int max) {
        return s.length() <= max ? s : s.substring(0, max - 1) + ".";
    }

    /** Saves report text to data/reports/<name>.txt and returns the path. */
    public static String saveReport(String name, String text) throws IOException {
        String path = FileManager.REPORTS_DIR + name + ".txt";
        FileManager.writeText(path, text);
        return path;
    }
}
