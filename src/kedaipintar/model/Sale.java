package kedaipintar.model;

/**
 * One sale (one product line) made at the POS.
 * File line: saleId,dateTime,productId,productName,quantity,total,profit,cashier
 * Example:   S0001,2026-12-03 10:15,P001,Kuih Lapis,2,3.00,1.40,ali
 * Explained in the video by: Ainul
 */
public class Sale {
    private String saleId;
    private String dateTime;     // "yyyy-MM-dd HH:mm"
    private String productId;
    private String productName;
    private int quantity;
    private double total;        // quantity * sellPrice
    private double profit;       // quantity * (sellPrice - costPrice)
    private String cashier;      // username who made the sale

    public Sale(String saleId, String dateTime, String productId, String productName,
                int quantity, double total, double profit, String cashier) {
        this.saleId = saleId;
        this.dateTime = dateTime;
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.total = total;
        this.profit = profit;
        this.cashier = cashier;
    }

    /** The date part only, e.g. "2026-12-03". */
    public String getDate() {
        return dateTime.substring(0, 10);
    }

    public String toFileLine() {
        return saleId + "," + dateTime + "," + productId + "," + productName + "," + quantity + ","
                + String.format("%.2f", total) + "," + String.format("%.2f", profit) + "," + cashier;
    }

    public String getSaleId() { return saleId; }
    public String getDateTime() { return dateTime; }
    public String getProductId() { return productId; }
    public String getProductName() { return productName; }
    public int getQuantity() { return quantity; }
    public double getTotal() { return total; }
    public double getProfit() { return profit; }
    public String getCashier() { return cashier; }
}
