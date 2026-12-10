package kedaipintar.gui;

import kedaipintar.data.Shop;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.Locale;

/**
 * A bar chart of sales for the last 7 days, drawn by hand with Graphics2D (no chart library).
 * Today's bar is darker. The 7 values live in a plain double[7] array.
 * Explained in the video by: Arisya
 */
public class SalesChart extends JComponent {
    private final Shop shop;
    private final double[] values = new double[7];
    private final String[] labels = new String[7];

    public SalesChart(Shop shop) {
        this.shop = shop;
        setPreferredSize(new Dimension(400, 260));
        reload();
    }

    /** Reads the last 7 days of sales from the Shop. */
    public void reload() {
        LocalDate today = LocalDate.now();
        for (int i = 0; i < 7; i++) {
            LocalDate d = today.minusDays(6 - i);
            values[i] = shop.getSalesBook().totalSales(d.toString(), d.toString());
            labels[i] = (i == 6) ? "Today" : d.getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.ENGLISH);
        }
        repaint();
    }

    /** Total of the 7 bars, for the card title. */
    public double total() {
        double t = 0;
        for (int i = 0; i < values.length; i++) t += values[i];
        return t;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight();
        int bottom = h - 26, top = 22;
        double max = 1;
        for (int i = 0; i < values.length; i++) if (values[i] > max) max = values[i];

        int gap = 18;
        int barW = (w - gap * 8) / 7;
        g2.setColor(Theme.BORDER);
        g2.drawLine(0, bottom, w, bottom);
        for (int i = 0; i < 7; i++) {
            int x = gap + i * (barW + gap);
            int barH = (int) ((bottom - top) * (values[i] / max));
            boolean today = (i == 6);
            g2.setColor(today ? Theme.ACCENT : Theme.CHART_BAR);
            g2.fillRoundRect(x, bottom - barH, barW, barH + 6, 10, 10);   // rounded top
            g2.setColor(Color.WHITE);
            g2.fillRect(x, bottom, barW, 6);                               // hide the rounded bottom

            g2.setFont(new Font("Segoe UI", today ? Font.BOLD : Font.PLAIN, 11));
            g2.setColor(today ? Theme.PRIMARY : Theme.TEXT_GREY);
            String v = String.valueOf(Math.round(values[i]));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(v, x + (barW - fm.stringWidth(v)) / 2, bottom - barH - 6);
            g2.setFont(new Font("Segoe UI", today ? Font.BOLD : Font.PLAIN, 12));
            fm = g2.getFontMetrics();
            g2.drawString(labels[i], x + (barW - fm.stringWidth(labels[i])) / 2, h - 6);
        }
        g2.dispose();
    }
}
