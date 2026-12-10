package kedaipintar.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * A product that goes bad (kuih, nasi lemak, bread...). Has an expiry date.
 * At risk when it expires within 2 days OR stock is low.
 * File line: PER,id,name,category,cost,price,qty,lowLevel,expiryDate
 * Explained in the video by: Ainul
 */
public class PerishableProduct extends Product {
    private LocalDate expiryDate;

    public PerishableProduct(String id, String name, String category, double costPrice,
                             double sellPrice, int quantity, int lowStockLevel, LocalDate expiryDate) {
        super(id, name, category, costPrice, sellPrice, quantity, lowStockLevel);
        this.expiryDate = expiryDate;
    }

    /** Days left until expiry (negative = already expired). */
    public long daysToExpiry() {
        return ChronoUnit.DAYS.between(LocalDate.now(), expiryDate);
    }

    public boolean isExpired() {
        return daysToExpiry() < 0;
    }

    /** true if it expires today, tomorrow or the day after (and is not expired yet). */
    public boolean isExpiringSoon() {
        long d = daysToExpiry();
        return d >= 0 && d <= 2;
    }

    @Override
    public boolean isAtRisk() {
        // at risk if it is expired / expiring soon while we still hold stock, or if stock is low
        boolean expiryProblem = quantity > 0 && (isExpired() || isExpiringSoon());
        return expiryProblem || isLowStock();
    }

    @Override
    public String getRiskReason() {
        String reason = "";
        if (quantity > 0 && isExpired()) {
            reason = "EXPIRED - remove " + quantity + " from the shelf";
        } else if (quantity > 0 && isExpiringSoon()) {
            long d = daysToExpiry();
            reason = (d == 0 ? "Expires TODAY" : "Expires in " + d + " day" + (d == 1 ? "" : "s"))
                    + " (" + quantity + " left)";
        }
        if (isLowStock()) {
            if (!reason.isEmpty()) reason += ", ";
            reason += "Low stock: " + quantity + " left";
        }
        return reason;
    }

    @Override
    public double suggestDiscountPercent() {
        if (quantity == 0 || isExpired()) return 0;   // nothing to sell / cannot be sold
        long d = daysToExpiry();
        if (d == 0) return 50;      // expires today: half price
        if (d == 1) return 30;
        if (d == 2) return 20;
        return 0;
    }

    @Override
    public String getType() { return "PER"; }

    @Override
    public String toFileLine() {
        return "PER," + id + "," + name + "," + category + ","
                + String.format("%.2f", costPrice) + "," + String.format("%.2f", sellPrice) + ","
                + quantity + "," + lowStockLevel + "," + expiryDate;
    }

    public LocalDate getExpiryDate() { return expiryDate; }
    public void setExpiryDate(LocalDate expiryDate) { this.expiryDate = expiryDate; }
}
