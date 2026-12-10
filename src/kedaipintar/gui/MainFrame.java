package kedaipintar.gui;

import kedaipintar.data.Shop;
import kedaipintar.model.Screens;
import kedaipintar.model.User;

import javax.swing.*;
import java.awt.*;

/**
 * Main window: a top bar with the logo, one tab per screen and the user, then the current screen
 * underneath (CardLayout). Only the tabs this user canAccess() are shown -> Owner sees 6, Cashier sees 2.
 * Explained in the video by: Arisya
 */
public class MainFrame extends JFrame {
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final String[] names = {Screens.DASHBOARD, Screens.POS, Screens.INVENTORY,
                                    Screens.EXPENSES, Screens.ADVISOR, Screens.REPORTS};
    private final String[] tabLabels = {"Dashboard", "Sell", "Inventory", "Expenses", "AI Advisor", "Reports"};
    private final BasePanel[] panels;
    private final JButton[] tabs = new JButton[names.length];

    public MainFrame(Shop shop, User user) {
        setTitle("KedaiPintar - " + user.getName() + " (" + user.getRole() + ")");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1260, 780);
        setMinimumSize(new Dimension(1100, 680));
        setLocationRelativeTo(null);

        DashboardPanel dashboard = new DashboardPanel(shop);
        panels = new BasePanel[]{dashboard, new PosPanel(shop), new InventoryPanel(shop),
                                 new ExpensePanel(shop), new AdvisorPanel(shop), new ReportPanel(shop)};
        dashboard.setOpenAdvisor(() -> open(4));      // the dashboard's AI button jumps to the AI tab

        // ---- top bar: logo | tabs | user ----
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(Color.WHITE);
        top.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
                BorderFactory.createEmptyBorder(0, 28, 0, 24)));
        top.setPreferredSize(new Dimension(0, 64));

        JLabel logo = new JLabel("<html><span style='color:#1F3864'>Kedai</span><span style='color:#2E86DE'>Pintar</span></html>");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        logo.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 28));
        top.add(logo, BorderLayout.WEST);

        JPanel tabBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        tabBar.setOpaque(false);
        int first = -1;
        for (int i = 0; i < names.length; i++) {
            if (!user.canAccess(names[i])) continue;        // polymorphism: Owner vs Cashier decide
            content.add(panels[i], names[i]);
            final int index = i;
            tabs[i] = new TabButton(tabLabels[i]);
            tabs[i].addActionListener(e -> open(index));
            tabBar.add(tabs[i]);
            if (first == -1) first = i;
        }
        top.add(tabBar, BorderLayout.CENTER);
        top.add(userChip(shop, user), BorderLayout.EAST);

        add(top, BorderLayout.NORTH);
        add(content, BorderLayout.CENTER);
        if (first != -1) open(first);
    }

    /** Shows a screen, reloads its data and underlines its tab. */
    private void open(int index) {
        if (tabs[index] == null) return;            // this user may not open that screen
        panels[index].refresh();                    // polymorphism: each screen refreshes itself
        cards.show(content, names[index]);
        for (int i = 0; i < tabs.length; i++) {
            if (tabs[i] != null) tabs[i].setSelected(i == index);
        }
    }

    /** Circle with initials + name + role + a Log out link. */
    private JPanel userChip(Shop shop, User user) {
        JPanel chip = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 14));
        chip.setOpaque(false);
        String initials = initials(user.getName());
        JLabel circle = new JLabel(initials, SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.PRIMARY);
                g2.fillOval(0, 0, getWidth() - 1, getHeight() - 1);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        circle.setPreferredSize(new Dimension(34, 34));
        circle.setForeground(Color.WHITE);
        circle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        JLabel name = new JLabel("<html><b>" + user.getName() + "</b><br><span style='color:#5B6577;font-size:9px'>"
                + (user.getRole().equals("OWNER") ? "Owner" : "Cashier") + "</span></html>");
        name.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        JButton logout = new JButton("Log out");
        logout.setFont(Theme.SMALL);
        logout.setForeground(Theme.ACCENT);
        logout.setContentAreaFilled(false);
        logout.setBorderPainted(false);
        logout.setFocusPainted(false);
        logout.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logout.addActionListener(e -> {
            shop.logout();
            new LoginFrame(shop).setVisible(true);
            dispose();
        });
        chip.add(circle);
        chip.add(name);
        chip.add(logout);
        return chip;
    }

    private static String initials(String name) {
        String[] parts = name.trim().split(" ");
        String s = parts[0].substring(0, 1);
        if (parts.length > 1) s += parts[parts.length - 1].substring(0, 1);
        return s.toUpperCase();
    }

    /** A flat tab: grey text, or blue text with a blue line under it when selected. */
    private static class TabButton extends JButton {
        TabButton(String text) {
            super(text);
            setFont(new Font("Segoe UI", Font.PLAIN, 14));
            setForeground(Theme.TEXT_GREY);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));
            // reserve the width of the BOLD text, so the tab never gets cut off when it is selected
            int boldWidth = getFontMetrics(new Font("Segoe UI", Font.BOLD, 14)).stringWidth(text);
            setPreferredSize(new Dimension(boldWidth + 40, 63));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        public void setSelected(boolean selected) {
            super.setSelected(selected);
            setForeground(selected ? Theme.ACCENT : Theme.TEXT_GREY);
            setFont(new Font("Segoe UI", selected ? Font.BOLD : Font.PLAIN, 14));
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (isSelected()) {
                g.setColor(Theme.ACCENT);
                g.fillRect(8, getHeight() - 3, getWidth() - 16, 3);
            }
        }
    }
}
