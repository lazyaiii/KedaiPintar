package kedaipintar.gui;

import kedaipintar.data.InputValidator;
import kedaipintar.data.Shop;
import kedaipintar.exceptions.*;
import kedaipintar.model.Product;
import kedaipintar.model.Sale;

import javax.swing.*;
import java.awt.*;

/**
 * Sell (POS): click a product (or type its ID), type the quantity, press Sell.
 * Every business rule is checked by the backend; each broken rule arrives here as its own exception.
 * Explained in the video by: Arisya (screen) and Ainul (the exceptions)
 */
public class PosPanel extends BasePanel {
    private final ArrayTableModel model = new ArrayTableModel(new String[]{"ID", "Product", "Price (RM)", "In stock"});
    private final JTable table = new JTable(model);
    private final JTextField idField = Theme.field(8);
    private final JTextField qtyField = Theme.field(5);
    private final JLabel chosen = new JLabel("No product chosen");
    private final JTextArea receipt = new JTextArea();
    private final JLabel todayTotal = new JLabel();
    private Product[] shown = new Product[0];

    public PosPanel(Shop shop) {
        super(shop, "Sell", "Click a product, type the quantity, press Sell. Stock and sales are saved straight away.");

        // ---- left: product list ----
        Theme.styleTable(table);
        table.getColumnModel().getColumn(0).setMaxWidth(70);
        table.getSelectionModel().addListSelectionListener(e -> {
            int r = table.getSelectedRow();
            if (r >= 0 && r < shown.length) {
                idField.setText(shown[r].getId());
                chosen.setText(shown[r].getName() + "  -  " + Theme.rm(shown[r].getSellPrice()));
                qtyField.requestFocus();
                qtyField.selectAll();
            }
        });
        body.add(Theme.scroll(table), BorderLayout.CENTER);

        // ---- right: sell box + receipt ----
        JPanel right = new JPanel(new BorderLayout(0, 14));
        right.setOpaque(false);
        right.setPreferredSize(new Dimension(380, 0));

        JPanel sellCard = Theme.card(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.HORIZONTAL; c.insets = new Insets(4, 4, 4, 4); c.gridx = 0; c.gridwidth = 2;
        JLabel h = new JLabel("New sale");
        h.setFont(Theme.HEAD);
        c.gridy = 0; sellCard.add(h, c);
        chosen.setForeground(Theme.PRIMARY);
        c.gridy = 1; sellCard.add(chosen, c);
        c.gridwidth = 1;
        c.gridy = 2; c.gridx = 0; sellCard.add(new JLabel("Product ID"), c);
        c.gridx = 1; sellCard.add(idField, c);
        c.gridy = 3; c.gridx = 0; sellCard.add(new JLabel("Quantity"), c);
        qtyField.setText("1");
        c.gridx = 1; sellCard.add(qtyField, c);
        JButton sellBtn = Theme.button("Sell", Theme.SUCCESS);
        c.gridy = 4; c.gridx = 0; c.gridwidth = 2; c.insets = new Insets(12, 4, 4, 4);
        sellCard.add(sellBtn, c);
        right.add(sellCard, BorderLayout.NORTH);

        JPanel receiptCard = Theme.card(new BorderLayout(0, 8));
        JLabel rh = new JLabel("Receipt (this session)");
        rh.setFont(Theme.HEAD);
        receipt.setFont(Theme.MONO);
        receipt.setEditable(false);
        todayTotal.setFont(Theme.HEAD);
        todayTotal.setForeground(Theme.SUCCESS);
        receiptCard.add(rh, BorderLayout.NORTH);
        receiptCard.add(Theme.scroll(receipt), BorderLayout.CENTER);
        receiptCard.add(todayTotal, BorderLayout.SOUTH);
        right.add(receiptCard, BorderLayout.CENTER);
        body.add(right, BorderLayout.EAST);

        sellBtn.addActionListener(e -> doSell());
        qtyField.addActionListener(e -> doSell());
    }

    private void doSell() {
        try {
            int qty = InputValidator.wholeNumber(qtyField.getText(), "Quantity", 1);
            Sale s = shop.sell(idField.getText().trim(), qty);
            receipt.append(String.format("%s  %-18s x%-3d %8.2f%n", s.getSaleId(),
                    cut(s.getProductName()), s.getQuantity(), s.getTotal()));
            qtyField.setText("1");
            refresh();
        } catch (InvalidInputException | ProductNotFoundException
                 | ExpiredProductException | InsufficientStockException ex) {
            Theme.showError(this, ex);          // each rule has its own exception and message
        }
    }

    private static String cut(String s) {
        return s.length() <= 18 ? s : s.substring(0, 17) + ".";
    }

    @Override
    public void refresh() {
        int keep = table.getSelectedRow();
        shown = shop.getInventory().getAll();
        Object[][] rows = new Object[shown.length][];
        for (int i = 0; i < shown.length; i++) {
            Product p = shown[i];
            rows[i] = new Object[]{p.getId(), p.getName(), String.format("%.2f", p.getSellPrice()), p.getQuantity()};
        }
        model.setRows(rows);
        if (keep >= 0 && keep < shown.length) table.setRowSelectionInterval(keep, keep);
        todayTotal.setText("Today's sales: " + Theme.rm(shop.todaySales()));
    }
}
