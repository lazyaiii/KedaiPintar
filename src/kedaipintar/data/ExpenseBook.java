package kedaipintar.data;

import kedaipintar.exceptions.InvalidInputException;
import kedaipintar.model.Expense;

/**
 * Every expense, in a plain array + counter.
 * Explained in the video by: Salwana
 */
public class ExpenseBook {
    public static final int MAX_EXPENSES = 2000;

    /** The categories the GUI offers. */
    public static final String[] CATEGORIES = {"Rent", "Supplies", "Utilities", "Salary", "Transport", "Other"};

    private Expense[] expenses = new Expense[MAX_EXPENSES];
    private int expenseCount = 0;

    /** Amount must be > 0 and category not empty, else InvalidInputException. */
    public void addExpense(Expense e) throws InvalidInputException {
        if (e.getAmount() <= 0) throw new InvalidInputException("Expense amount must be more than RM0.");
        if (e.getCategory() == null || e.getCategory().trim().isEmpty()) {
            throw new InvalidInputException("Please choose an expense category.");
        }
        if (expenseCount >= MAX_EXPENSES) throw new InvalidInputException("Expense book is full.");
        expenses[expenseCount] = e;
        expenseCount++;
    }

    private static boolean inRange(String date, String from, String to) {
        return date.compareTo(from) >= 0 && date.compareTo(to) <= 0;
    }

    /** Total expenses between two dates (inclusive). */
    public double totalExpenses(String fromDate, String toDate) {
        double sum = 0;
        for (int i = 0; i < expenseCount; i++) {
            if (inRange(expenses[i].getDate(), fromDate, toDate)) sum += expenses[i].getAmount();
        }
        return sum;
    }

    /** Total for one category between two dates - the AI uses this to spot rising costs. */
    public double totalForCategory(String category, String fromDate, String toDate) {
        double sum = 0;
        for (int i = 0; i < expenseCount; i++) {
            Expense e = expenses[i];
            if (e.getCategory().equalsIgnoreCase(category) && inRange(e.getDate(), fromDate, toDate)) {
                sum += e.getAmount();
            }
        }
        return sum;
    }

    public Expense[] getAll() {
        Expense[] copy = new Expense[expenseCount];
        for (int i = 0; i < expenseCount; i++) copy[i] = expenses[i];
        return copy;
    }

    public String nextId() {
        int max = 0;
        for (int i = 0; i < expenseCount; i++) {
            try {
                int n = Integer.parseInt(expenses[i].getId().substring(1));
                if (n > max) max = n;
            } catch (NumberFormatException | StringIndexOutOfBoundsException e) { /* ignore */ }
        }
        return String.format("E%03d", max + 1);
    }

    public int getCount() { return expenseCount; }
}
