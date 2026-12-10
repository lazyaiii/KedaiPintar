package kedaipintar.gui;

import kedaipintar.data.InputValidator;
import kedaipintar.data.ReportGenerator;
import kedaipintar.data.Shop;
import kedaipintar.exceptions.InvalidInputException;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;

/**
 * Reports: build a daily or weekly report, read it, and save it to data/reports/ as a .txt file.
 * Explained in the video by: Salwana
 */
public class ReportPanel extends BasePanel {
    private final JTextField dateField = Theme.field(10);
    private final JTextArea output = new JTextArea();
    private String lastName = null;     // file name for the report on screen

    public ReportPanel(Shop shop) {
        super(shop, "Reports", "Daily and weekly reports. Saved reports go to data/reports/.");

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        bar.setOpaque(false);
        bar.add(new JLabel("Date (yyyy-mm-dd)"));
        bar.add(dateField);
        JButton daily = Theme.button("Daily report");
        JButton weekly = Theme.button("Weekly report", Theme.PURPLE);
        JButton save = Theme.button("Save to file", Theme.SUCCESS);
        bar.add(daily);
        bar.add(weekly);
        bar.add(Box.createHorizontalStrut(16));
        bar.add(save);
        body.add(bar, BorderLayout.NORTH);

        output.setFont(Theme.MONO);
        output.setEditable(false);
        output.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        body.add(Theme.scroll(output), BorderLayout.CENTER);

        daily.addActionListener(e -> build(false));
        weekly.addActionListener(e -> build(true));
        save.addActionListener(e -> doSave());
    }

    private void build(boolean weekly) {
        try {
            String date = InputValidator.date(dateField.getText(), "Date").toString();
            if (weekly) {
                output.setText(ReportGenerator.buildWeeklyReport(date, shop.getSalesBook(),
                        shop.getExpenseBook(), shop.getInventory()));
                lastName = "weekly_" + date;
            } else {
                output.setText(ReportGenerator.buildDailyReport(date, shop.getSalesBook(), shop.getInventory()));
                lastName = "daily_" + date;
            }
            output.setCaretPosition(0);
        } catch (InvalidInputException ex) {
            Theme.showError(this, ex);
        }
    }

    private void doSave() {
        if (lastName == null) {
            JOptionPane.showMessageDialog(this, "Build a daily or weekly report first.");
            return;
        }
        try {
            String path = ReportGenerator.saveReport(lastName, output.getText());
            Theme.showInfo(this, "Report saved to " + path);
        } catch (IOException ex) {
            Theme.showError(this, ex);
        }
    }

    @Override
    public void refresh() {
        if (dateField.getText().isEmpty()) dateField.setText(Shop.today());
        if (lastName == null) build(true);       // show this week's report when the screen first opens
    }
}
