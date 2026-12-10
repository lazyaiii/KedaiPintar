package kedaipintar.gui;

import kedaipintar.data.Shop;
import kedaipintar.exceptions.InvalidInputException;
import kedaipintar.exceptions.ProductNotFoundException;
import kedaipintar.model.Owner;
import kedaipintar.model.PerishableProduct;
import kedaipintar.model.Product;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;

/**
 * Inventory: see, search, add, edit and delete products.
 * Cashiers can only look and search; the Add / Edit / Delete buttons are for the Owner.
 * Explained in the video by: Arisya
 */
public class InventoryPanel extends BasePanel {
    private final ArrayTableModel model = new ArrayTableModel(new String[]{
            "ID", "Type", "Name", "Category", "Cost", "Price", "Stock", "Alert", "Expiry", "Status"});
    private final JTable table = new JTable(model);
    private final JTextField searchField = Theme.field(16);
    private Product[] shown = new Product[0];     // the products currently in the table, row by row

    public InventoryPanel(Shop shop) {
        super(shop, "Inventory", "All your products. Red rows need attention.");

        // ---- toolbar ----
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        bar.setOpaque(false);
        JButton searchBtn = Theme.button("Search");
        JButton allBtn = Theme.button("Show all", Theme.TEXT_GREY);
        bar.add(searchField);
        bar.add(searchBtn);
        bar.add(allBtn);
        searchBtn.addActionListener(e -> doSearch());
        searchField.addActionListener(e -> doSearch());
        allBtn.addActionListener(e -> { searchField.setText(""); refresh(); });

        if (shop.getCurrentUser() instanceof Owner) {            // only the owner may change products
            bar.add(Box.createHorizontalStrut(20));
            JButton addBtn = Theme.button("+ Add product", Theme.SUCCESS);
            JButton editBtn = Theme.button("Edit", Theme.WARNING);
            JButton delBtn = Theme.button("Delete", Theme.DANGER);
            bar.add(addBtn);
            bar.add(editBtn);
            bar.add(delBtn);
            addBtn.addActionListener(e -> productDialog(null));
            editBtn.addActionListener(e -> {
                Product p = selected();
                if (p != null) productDialog(p);
            });
            delBtn.addActionListener(e -> doDelete());
        }
        body.add(bar, BorderLayout.NORTH);

        // ---- table ----
        Theme.styleTable(table);
        int[] widths = {68, 96, 175, 92, 58, 58, 66, 58, 100, 170};
        for (int i = 0; i < widths.length; i++) table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                Component comp = super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                if (!sel) comp.setBackground(r < shown.length && shown[r].isAtRisk() ? Theme.RISK_ROW : Color.WHITE);
                comp.setForeground(c == 9 && r < shown.length && shown[r].isAtRisk() ? Theme.DANGER : Theme.TEXT);
                return comp;
            }
        });
        body.add(Theme.scroll(table), BorderLayout.CENTER);
    }

    /** Puts an array of products into the table. */
    private void show(Product[] products) {
        shown = products;
        Object[][] rows = new Object[products.length][];
        for (int i = 0; i < products.length; i++) {
            Product p = products[i];
            String expiry = (p instanceof PerishableProduct) ? ((PerishableProduct) p).getExpiryDate().toString() : "-";
            String status = p.isAtRisk() ? p.getRiskReason() : "OK";
            rows[i] = new Object[]{p.getId(), p.getTypeLabel(), p.getName(), p.getCategory(),
                    String.format("%.2f", p.getCostPrice()), String.format("%.2f", p.getSellPrice()),
                    p.getQuantity(), p.getLowStockLevel(), expiry, status};
        }
        model.setRows(rows);
    }

    @Override
    public void refresh() {
        show(shop.getInventory().getAll());
    }

    private void doSearch() {
        if (searchField.getText().trim().isEmpty()) { refresh(); return; }
        try {
            show(shop.getInventory().search(searchField.getText()));
        } catch (ProductNotFoundException ex) {
            Theme.showError(this, ex);
        }
    }

    /** The product on the selected row, or null (with a message) if nothing is selected. */
    private Product selected() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= shown.length) {
            JOptionPane.showMessageDialog(this, "Click a product in the table first.");
            return null;
        }
        return shown[row];
    }

    private void doDelete() {
        Product p = selected();
        if (p == null) return;
        int ok = JOptionPane.showConfirmDialog(this, "Delete " + p.getName() + " (" + p.getId() + ")?",
                "Delete product", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (ok != JOptionPane.YES_OPTION) return;
        try {
            shop.deleteProduct(p.getId());
            refresh();
        } catch (ProductNotFoundException ex) {
            Theme.showError(this, ex);
        }
    }

    /** One form for both Add (existing == null) and Edit. Keeps asking until the input is valid or Cancel. */
    private void productDialog(Product existing) {
        boolean adding = existing == null;
        JRadioButton perBtn = new JRadioButton("Perishable (has expiry date)", true);
        JRadioButton pkgBtn = new JRadioButton("Packaged (no expiry)");
        ButtonGroup g = new ButtonGroup();
        g.add(perBtn);
        g.add(pkgBtn);
        JTextField name = Theme.field(18), category = Theme.field(18), cost = Theme.field(8), price = Theme.field(8),
                qty = Theme.field(8), low = Theme.field(8), expiry = Theme.field(10);

        if (!adding) {
            boolean per = existing instanceof PerishableProduct;
            perBtn.setSelected(per);
            pkgBtn.setSelected(!per);
            perBtn.setEnabled(false);
            pkgBtn.setEnabled(false);
            name.setText(existing.getName());
            category.setText(existing.getCategory());
            cost.setText(String.format("%.2f", existing.getCostPrice()));
            price.setText(String.format("%.2f", existing.getSellPrice()));
            qty.setText(String.valueOf(existing.getQuantity()));
            low.setText(String.valueOf(existing.getLowStockLevel()));
            if (per) expiry.setText(((PerishableProduct) existing).getExpiryDate().toString());
        } else {
            category.setText("Food");
            expiry.setText(java.time.LocalDate.now().plusDays(3).toString());
        }
        perBtn.addActionListener(e -> expiry.setEnabled(true));
        pkgBtn.addActionListener(e -> expiry.setEnabled(false));
        expiry.setEnabled(perBtn.isSelected());

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.setBackground(Color.WHITE);
        form.add(perBtn); form.add(pkgBtn);
        form.add(new JLabel("Name")); form.add(name);
        form.add(new JLabel("Category")); form.add(category);
        form.add(new JLabel("Cost price (RM)")); form.add(cost);
        form.add(new JLabel("Sell price (RM)")); form.add(price);
        form.add(new JLabel("Stock quantity")); form.add(qty);
        form.add(new JLabel("Alert when stock is at or below")); form.add(low);
        form.add(new JLabel("Expiry date (yyyy-mm-dd)")); form.add(expiry);

        while (true) {
            int res = JOptionPane.showConfirmDialog(this, form, adding ? "Add product" : "Edit " + existing.getId(),
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (res != JOptionPane.OK_OPTION) return;
            try {
                if (adding) {
                    Product p = shop.addProduct(perBtn.isSelected(), name.getText(), category.getText(), cost.getText(),
                            price.getText(), qty.getText(), low.getText(), expiry.getText());
                    Theme.showInfo(this, p.getName() + " added as " + p.getId() + ".");
                } else {
                    shop.updateProduct(existing.getId(), name.getText(), category.getText(), cost.getText(),
                            price.getText(), qty.getText(), low.getText(), expiry.getText());
                }
                refresh();
                return;
            } catch (InvalidInputException | ProductNotFoundException ex) {
                Theme.showError(this, ex);       // show the problem, then open the form again
            }
        }
    }
}
