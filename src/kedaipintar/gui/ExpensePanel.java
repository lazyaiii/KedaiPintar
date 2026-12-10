package kedaipintar.gui;

import kedaipintar.data.ExpenseBook;
import kedaipintar.data.Shop;
import kedaipintar.exceptions.InvalidInputException;
import kedaipintar.model.Expense;

import javax.swing.*;
import java.awt.*;

/**
 * Expenses: record rent, supplies, salary... (Owner only). Newest first.
 * Explained in the video by: Arisya
 */
public class ExpensePanel extends BasePanel {
    private final JComboBox<String> category = new JComboBox<>(ExpenseBook.CATEGORIES);
    private final JTextField description = Theme.field(20);
    private final JTextField amount = Theme.field(8);
    private final ArrayTableModel model = new ArrayTableModel(new String[]{"ID", "Date", "Category", "Description", "Amount (RM)"});
    private final JLabel weekTotal = new JLabel();

    public ExpensePanel(Shop shop) {
        super(shop, "Expenses", "Every ringgit going out. The AI uses this to spot rising costs.");

        JPanel form = Theme.card(new FlowLayout(FlowLayout.LEFT, 10, 4));
        form.add(new JLabel("Category"));
        form.add(category);
        form.add(new JLabel("Description"));
        form.add(description);
        form.add(new JLabel("Amount (RM)"));
        form.add(amount);
        JButton addBtn = Theme.button("+ Add expense", Theme.SUCCESS);
        form.add(addBtn);
        body.add(form, BorderLayout.NORTH);

        JTable table = new JTable(model);
        Theme.styleTable(table);
        table.getColumnModel().getColumn(0).setMaxWidth(70);
        body.add(Theme.scroll(table), BorderLayout.CENTER);

        weekTotal.setFont(Theme.HEAD);
        weekTotal.setForeground(Theme.DANGER);
        body.add(weekTotal, BorderLayout.SOUTH);

        addBtn.addActionListener(e -> doAdd());
        amount.addActionListener(e -> doAdd());
    }

    private void doAdd() {
        try {
            Expense ex = shop.addExpense((String) category.getSelectedItem(), description.getText(), amount.getText());
            description.setText("");
            amount.setText("");
            refresh();
            Theme.showInfo(this, "Saved " + ex.getCategory() + ": " + Theme.rm(ex.getAmount()));
        } catch (InvalidInputException ex) {
            Theme.showError(this, ex);
        }
    }

    @Override
    public void refresh() {
        Expense[] all = shop.getExpenseBook().getAll();
        Object[][] rows = new Object[all.length][];
        for (int i = 0; i < all.length; i++) {
            Expense e = all[all.length - 1 - i];            // newest first
            rows[i] = new Object[]{e.getId(), e.getDate(), e.getCategory(), e.getDescription(),
                    String.format("%.2f", e.getAmount())};
        }
        model.setRows(rows);
        weekTotal.setText("Last 7 days: " + Theme.rm(shop.getExpenseBook().totalExpenses(Shop.weekStart(), Shop.today())));
    }
}
