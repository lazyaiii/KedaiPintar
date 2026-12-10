package kedaipintar.model;

/**
 * A product that does not expire soon (canned drinks, teh tarik packs, snacks...).
 * At risk only when stock is low. Never suggests a discount.
 * File line: PKG,id,name,category,cost,price,qty,lowLevel
 * Explained in the video by: Ainul
 */
public class PackagedProduct extends Product {

    public PackagedProduct(String id, String name, String category, double costPrice,
                           double sellPrice, int quantity, int lowStockLevel) {
        super(id, name, category, costPrice, sellPrice, quantity, lowStockLevel);
    }

    @Override
    public boolean isAtRisk() {
        return isLowStock();   // packaged goods only worry about running out
    }

    @Override
    public String getRiskReason() {
        if (!isLowStock()) return "";
        return quantity == 0 ? "OUT OF STOCK" : "Low stock: " + quantity + " left";
    }

    @Override
    public double suggestDiscountPercent() {
        return 0; // packaged goods don't expire soon, so no discount needed
    }

    @Override
    public String getType() { return "PKG"; }

    @Override
    public String toFileLine() {
        return "PKG," + id + "," + name + "," + category + ","
                + String.format("%.2f", costPrice) + "," + String.format("%.2f", sellPrice) + ","
                + quantity + "," + lowStockLevel;
    }
}
