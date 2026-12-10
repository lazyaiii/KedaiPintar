package kedaipintar.model;

/**
 * One business expense (rent, supplies, salary, utilities...).
 * File line: id,date,category,description,amount
 * Example:   E001,2026-12-01,Rent,Stall rent December,300.00
 * Explained in the video by: Ainul
 */
public class Expense {
    private String id;
    private String date;          // "yyyy-MM-dd"
    private String category;
    private String description;
    private double amount;

    public Expense(String id, String date, String category, String description, double amount) {
        this.id = id;
        this.date = date;
        this.category = category;
        this.description = description;
        this.amount = amount;
    }

    public String toFileLine() {
        return id + "," + date + "," + category + "," + description + "," + String.format("%.2f", amount);
    }

    public String getId() { return id; }
    public String getDate() { return date; }
    public String getCategory() { return category; }
    public String getDescription() { return description; }
    public double getAmount() { return amount; }
}
