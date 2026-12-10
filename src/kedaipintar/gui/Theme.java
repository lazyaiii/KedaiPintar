package kedaipintar.gui;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;

/**
 * ONE place for colours, fonts and ready-made components, so every screen looks the same.
 * Change a colour here -> the whole app changes.
 * Explained in the video by: Arisya
 */
public class Theme {
    public static final Color PRIMARY   = new Color(0x1F3864);   // dark blue: logo, titles
    public static final Color ACCENT    = new Color(0x2E86DE);   // main buttons, active tab, chart
    public static final Color BG        = new Color(0xF5F7FB);   // page background
    public static final Color CARD      = Color.WHITE;
    public static final Color DANGER    = new Color(0xC2410C);   // expiring / errors (orange-red)
    public static final Color SUCCESS   = new Color(0x1A7F45);
    public static final Color WARNING   = new Color(0xD97706);
    public static final Color PURPLE    = new Color(0x6D3FC0);   // AI
    public static final Color TEXT      = new Color(0x1E2430);
    public static final Color TEXT_GREY = new Color(0x5B6577);
    public static final Color BORDER    = new Color(0xE3E8F0);
    public static final Color RISK_ROW  = new Color(0xFDEEE4);
    public static final Color CHART_BAR = new Color(0xBCD6F5);
    public static final Color PILL_ORANGE_BG = new Color(0xFDEEE4);
    public static final Color PILL_BLUE_BG   = new Color(0xE5EEFC);
    public static final Color PILL_BLUE      = new Color(0x1D4ED8);

    public static final Font TITLE = new Font("Segoe UI", Font.BOLD, 24);
    public static final Font HEAD  = new Font("Segoe UI", Font.BOLD, 15);
    public static final Font BODY  = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font SMALL = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font BIG   = new Font("Segoe UI", Font.BOLD, 26);
    public static final Font MONO  = new Font(Font.MONOSPACED, Font.PLAIN, 13);

    /** Call once at start-up: same look on Windows, Mac and Linux. */
    public static void install() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            // keep the default look - the app still works
        }
        UIManager.put("Label.font", BODY);
        UIManager.put("TextField.font", BODY);
        UIManager.put("PasswordField.font", BODY);
        UIManager.put("ComboBox.font", BODY);
        UIManager.put("RadioButton.font", BODY);
        UIManager.put("OptionPane.messageFont", BODY);
        UIManager.put("OptionPane.buttonFont", HEAD);
        UIManager.put("Panel.background", BG);
        UIManager.put("OptionPane.background", Color.WHITE);
    }

    /** A rounded, coloured button that gets darker when the mouse is over it. */
    public static JButton button(String text, Color color) {
        JButton b = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color c = getBackground();
                if (getModel().isPressed()) c = c.darker().darker();
                else if (getModel().isRollover()) c = c.darker();
                g2.setColor(c);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setFont(HEAD);
        b.setBackground(color);
        b.setForeground(Color.WHITE);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setOpaque(false);
        b.setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static JButton button(String text) {
        return button(text, ACCENT);
    }

    /** A page title label. */
    public static JLabel title(String text) {
        JLabel l = new JLabel(text);
        l.setFont(TITLE);
        l.setForeground(PRIMARY);
        return l;
    }

    /** Grey helper text. */
    public static JLabel hint(String text) {
        JLabel l = new JLabel(text);
        l.setFont(SMALL);
        l.setForeground(TEXT_GREY);
        return l;
    }

    /** A text field with padding. */
    public static JTextField field(int columns) {
        JTextField f = new JTextField(columns);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER), BorderFactory.createEmptyBorder(6, 8, 6, 8)));
        return f;
    }

    /** A white rounded panel (a "card"). */
    public static JPanel card(LayoutManager layout) {
        JPanel p = new JPanel(layout) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CARD);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                g2.setColor(BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                g2.dispose();
            }
        };
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        return p;
    }

    /** Makes a table look clean: taller rows, coloured header, no editing look. */
    public static void styleTable(JTable t) {
        t.setFont(BODY);
        t.setRowHeight(30);
        t.setShowVerticalLines(false);
        t.setGridColor(BORDER);
        t.setSelectionBackground(new Color(0xD6E8FB));
        t.setSelectionForeground(TEXT);
        t.setFillsViewportHeight(true);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JTableHeader h = t.getTableHeader();
        h.setReorderingAllowed(false);
        h.setDefaultRenderer(new DefaultTableCellRenderer() {        // dark blue header with padding
            @Override
            public Component getTableCellRendererComponent(JTable tb, Object v, boolean s, boolean f, int r, int c) {
                super.getTableCellRendererComponent(tb, v, s, f, r, c);
                setBackground(PRIMARY);
                setForeground(Color.WHITE);
                setFont(HEAD);
                setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
                return this;
            }
        });
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {   // padding inside every cell
            @Override
            public Component getTableCellRendererComponent(JTable tb, Object v, boolean s, boolean f, int r, int c) {
                super.getTableCellRendererComponent(tb, v, s, f, r, c);
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                return this;
            }
        });
        h.setPreferredSize(new Dimension(0, 34));
    }

    /** Wraps a table in a scroll pane with a light border. */
    public static JScrollPane scroll(Component c) {
        JScrollPane sp = new JScrollPane(c);
        sp.setBorder(BorderFactory.createLineBorder(BORDER));
        sp.getViewport().setBackground(Color.WHITE);
        return sp;
    }

    /** Shows any exception message in a friendly pop-up. Used in every catch block. */
    public static void showError(Component parent, Exception e) {
        String type = e.getClass().getSimpleName().replace("Exception", "");
        JOptionPane.showMessageDialog(parent, e.getMessage(), "Oops - " + type, JOptionPane.ERROR_MESSAGE);
    }

    public static void showInfo(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Done", JOptionPane.INFORMATION_MESSAGE);
    }

    /** A small rounded label, e.g. "50% off" in orange or "Restock" in blue. */
    public static JLabel pill(String text, Color fg, Color bg) {
        JLabel l = new JLabel(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        l.setFont(new Font("Segoe UI", Font.BOLD, 12));
        l.setForeground(fg);
        l.setBorder(BorderFactory.createEmptyBorder(4, 11, 4, 11));
        return l;
    }

    /** "RM 12.50" */
    public static String rm(double amount) {
        if (amount < 0) return String.format("-RM %.2f", -amount);   // "-RM 85.70", not "RM -85.70"
        return String.format("RM %.2f", amount);
    }
}
