package kedaipintar.data;

import kedaipintar.model.Sale;

/**
 * Every sale ever made, in a plain array + counter.
 * Dates are Strings "yyyy-MM-dd". Because of that format, compareTo() puts them in date order:
 * "2026-12-01".compareTo("2026-12-05") < 0.
 * Explained in the video by: Salwana
 */
public class SalesBook {
    public static final int MAX_SALES = 10000;

    private Sale[] sales = new Sale[MAX_SALES];
    private int saleCount = 0;

    public void addSale(Sale s) {
        if (saleCount >= MAX_SALES) {
            System.out.println("Sales book is full - sale not stored.");
            return;
        }
        sales[saleCount] = s;
        saleCount++;
    }

    /** true if date is between from and to (both included). */
    private static boolean inRange(String date, String from, String to) {
        return date.compareTo(from) >= 0 && date.compareTo(to) <= 0;
    }

    /** Total money taken between two dates (inclusive). */
    public double totalSales(String fromDate, String toDate) {
        double sum = 0;
        for (int i = 0; i < saleCount; i++) {
            if (inRange(sales[i].getDate(), fromDate, toDate)) sum += sales[i].getTotal();
        }
        return sum;
    }

    /** Total profit between two dates (inclusive). */
    public double totalProfit(String fromDate, String toDate) {
        double sum = 0;
        for (int i = 0; i < saleCount; i++) {
            if (inRange(sales[i].getDate(), fromDate, toDate)) sum += sales[i].getProfit();
        }
        return sum;
    }

    /** Number of sales (receipt lines) between two dates. */
    public int countSales(String fromDate, String toDate) {
        int c = 0;
        for (int i = 0; i < saleCount; i++) {
            if (inRange(sales[i].getDate(), fromDate, toDate)) c++;
        }
        return c;
    }

    /** How many units of one product were sold between two dates. Used by the AI and reports. */
    public int unitsSold(String productId, String fromDate, String toDate) {
        int units = 0;
        for (int i = 0; i < saleCount; i++) {
            Sale s = sales[i];
            if (s.getProductId().equalsIgnoreCase(productId) && inRange(s.getDate(), fromDate, toDate)) {
                units += s.getQuantity();
            }
        }
        return units;
    }

    /** Sales made on one date (count first, then fill). */
    public Sale[] getSalesOn(String date) {
        int count = 0;
        for (int i = 0; i < saleCount; i++) {
            if (sales[i].getDate().equals(date)) count++;
        }
        Sale[] result = new Sale[count];
        int r = 0;
        for (int i = 0; i < saleCount; i++) {
            if (sales[i].getDate().equals(date)) result[r++] = sales[i];
        }
        return result;
    }

    public Sale[] getAll() {
        Sale[] copy = new Sale[saleCount];
        for (int i = 0; i < saleCount; i++) copy[i] = sales[i];
        return copy;
    }

    /** Next ID like S0001 (based on the biggest number used so far). */
    public String nextId() {
        int max = 0;
        for (int i = 0; i < saleCount; i++) {
            try {
                int n = Integer.parseInt(sales[i].getSaleId().substring(1));
                if (n > max) max = n;
            } catch (NumberFormatException | StringIndexOutOfBoundsException e) { /* ignore */ }
        }
        return String.format("S%04d", max + 1);
    }

    public int getCount() { return saleCount; }
}
