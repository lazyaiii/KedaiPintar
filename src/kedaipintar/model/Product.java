package kedaipintar.model;

/**
 * Abstract parent of every product the shop sells.
 * Subclasses: PerishableProduct (has expiry date), PackagedProduct (no expiry).
 * They override isAtRisk(), getRiskReason(), suggestDiscountPercent(), getType(), toFileLine()
 * -> this is our MAIN inheritance + polymorphism example for the video.
 * Explained in the video by: Ainul
 */
public abstract class Product {
    protected String id;          // e.g. P001
    protected String name;        // e.g. Kuih Lapis
    protected String category;    // e.g. Food, Drinks, Snacks
    protected double costPrice;   // what the shop pays
    protected double sellPrice;   // what the customer pays
    protected int quantity;       // units in stock
    protected int lowStockLevel;  // alert when quantity <= this

    public Product(String id, String name, String category, double costPrice,
                   double sellPrice, int quantity, int lowStockLevel) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.costPrice = costPrice;
        this.sellPrice = sellPrice;
        this.quantity = quantity;
        this.lowStockLevel = lowStockLevel;
    }

    /** true when stock is at or below the low-stock level. Same rule for every product. */
    public boolean isLowStock() {
        return quantity <= lowStockLevel;
    }

    /** true if the owner should act on this product now (restock / discount). Different per subclass. */
    public abstract boolean isAtRisk();

    /** Short reason shown on the dashboard, e.g. "Expires in 1 day" or "Only 3 left". */
    public abstract String getRiskReason();

    /** Suggested discount in percent (0 = no discount). Different per subclass. */
    public abstract double suggestDiscountPercent();

    /** "PER" or "PKG" - first word of the line in products.txt. */
    public abstract String getType();

    /** One line for products.txt (see README for the format). */
    public abstract String toFileLine();

    /** Word shown in tables: "Perishable" or "Packaged". */
    public String getTypeLabel() {
        return getType().equals("PER") ? "Perishable" : "Packaged";
    }

    /** Profit made on one unit. */
    public double getProfitPerUnit() {
        return sellPrice - costPrice;
    }

    // ---- getters & setters ----
    public String getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public double getCostPrice() { return costPrice; }
    public double getSellPrice() { return sellPrice; }
    public int getQuantity() { return quantity; }
    public int getLowStockLevel() { return lowStockLevel; }

    public void setName(String name) { this.name = name; }
    public void setCategory(String category) { this.category = category; }
    public void setCostPrice(double costPrice) { this.costPrice = costPrice; }
    public void setSellPrice(double sellPrice) { this.sellPrice = sellPrice; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public void setLowStockLevel(int lowStockLevel) { this.lowStockLevel = lowStockLevel; }
}
