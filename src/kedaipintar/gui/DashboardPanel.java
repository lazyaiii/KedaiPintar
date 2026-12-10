package kedaipintar.gui;

import kedaipintar.data.Shop;
import kedaipintar.model.PerishableProduct;
import kedaipintar.model.Product;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Dashboard: greeting, 4 number cards, a 7-day sales chart and the "needs attention" list.
 * Explained in the video by: Arisya
 */
public class DashboardPanel extends BasePanel {
    private final JLabel greeting = new JLabel();
    private final JLabel salesToday = new JLabel(), salesSub = new JLabel();
    private final JLabel profitToday = new JLabel(), profitSub = new JLabel();
    private final JLabel netWeek = new JLabel(), netSub = new JLabel();
    private final JLabel attention = new JLabel(), attentionSub = new JLabel();
    private final SalesChart chart;
    private final JLabel chartTotal = new JLabel();
    private final JPanel list = new JPanel();
    private Runnable openAdvisor = () -> { };

    public DashboardPanel(Shop shop) {
        super(shop, "Dashboard", "How your shop is doing today");
        chart = new SalesChart(shop);

        // replace the standard header with a greeting + date
        removeAll();
        setLayout(new BorderLayout(0, 18));
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        greeting.setFont(Theme.TITLE);
        greeting.setForeground(Theme.PRIMARY);
        header.add(greeting, BorderLayout.WEST);
        JLabel date = Theme.hint(LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMM yyyy", Locale.ENGLISH)));
        date.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        header.add(date, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 16));
        center.setOpaque(false);

        JPanel stats = new JPanel(new GridLayout(1, 4, 16, 0));
        stats.setOpaque(false);
        stats.add(statCard("Sales today", salesToday, salesSub));
        stats.add(statCard("Profit today", profitToday, profitSub));
        stats.add(statCard("Net profit, 7 days", netWeek, netSub));
        stats.add(statCard("Needs attention", attention, attentionSub));
        center.add(stats, BorderLayout.NORTH);

        JPanel bottom = new JPanel(new GridBagLayout());
        bottom.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH; c.weighty = 1;
        c.gridx = 0; c.weightx = 1.35; c.insets = new Insets(0, 0, 0, 8);
        bottom.add(chartCard(), c);
        c.gridx = 1; c.weightx = 1; c.insets = new Insets(0, 8, 0, 0);
        bottom.add(attentionCard(), c);
        center.add(bottom, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);
    }

    /** MainFrame gives us a way to open the AI Advisor tab. */
    public void setOpenAdvisor(Runnable r) {
        this.openAdvisor = r;
    }

    private JPanel statCard(String label, JLabel value, JLabel sub) {
        JPanel card = Theme.card(new GridLayout(3, 1, 0, 2));
        JLabel l = Theme.hint(label);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        value.setFont(Theme.BIG);
        value.setForeground(Theme.TEXT);
        sub.setFont(Theme.SMALL);
        sub.setForeground(Theme.TEXT_GREY);
        card.add(l);
        card.add(value);
        card.add(sub);
        return card;
    }

    private JPanel chartCard() {
        JPanel card = Theme.card(new BorderLayout(0, 10));
        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        JLabel t = new JLabel("Sales, last 7 days");
        t.setFont(Theme.HEAD);
        head.add(t, BorderLayout.WEST);
        chartTotal.setFont(Theme.SMALL);
        chartTotal.setForeground(Theme.TEXT_GREY);
        head.add(chartTotal, BorderLayout.EAST);
        card.add(head, BorderLayout.NORTH);
        card.add(chart, BorderLayout.CENTER);
        return card;
    }

    private JPanel attentionCard() {
        JPanel card = Theme.card(new BorderLayout(0, 8));
        JLabel t = new JLabel("Needs attention now");
        t.setFont(Theme.HEAD);
        card.add(t, BorderLayout.NORTH);
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        list.setOpaque(false);
        JScrollPane sp = new JScrollPane(list);
        sp.setBorder(null);
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        card.add(sp, BorderLayout.CENTER);
        JButton ai = Theme.button("Get today's AI briefing", Theme.PURPLE);
        ai.addActionListener(e -> openAdvisor.run());
        card.add(ai, BorderLayout.SOUTH);
        return card;
    }

    /** One line of the attention list: name + reason on the left, a coloured pill on the right. */
    private JPanel attentionRow(Product p) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setOpaque(false);
        row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0xEEF1F6)),
                BorderFactory.createEmptyBorder(8, 0, 8, 0)));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
        JLabel name = new JLabel("<html><b>" + p.getName() + "</b><br><span style='color:#5B6577;font-size:9px'>"
                + p.getRiskReason() + "</span></html>");
        name.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        row.add(name, BorderLayout.CENTER);

        JLabel pill;
        if (p.suggestDiscountPercent() > 0) {
            pill = Theme.pill((int) p.suggestDiscountPercent() + "% off", Theme.DANGER, Theme.PILL_ORANGE_BG);
        } else if (p instanceof PerishableProduct && ((PerishableProduct) p).isExpired()) {
            pill = Theme.pill("Remove", Theme.DANGER, Theme.PILL_ORANGE_BG);
        } else {
            pill = Theme.pill("Restock", Theme.PILL_BLUE, Theme.PILL_BLUE_BG);
        }
        JPanel pillWrap = new JPanel(new GridBagLayout());
        pillWrap.setOpaque(false);
        pillWrap.add(pill);
        row.add(pillWrap, BorderLayout.EAST);
        return row;
    }

    @Override
    public void refresh() {
        int hour = LocalTime.now().getHour();
        String hello = hour < 12 ? "Good morning" : hour < 18 ? "Good afternoon" : "Good evening";
        String who = shop.getCurrentUser() == null ? "" : ", " + shop.getCurrentUser().getName();
        greeting.setText(hello + who);

        salesToday.setText(Theme.rm(shop.todaySales()));
        salesSub.setText(shop.todaySaleCount() + " receipts");
        salesSub.setForeground(Theme.SUCCESS);
        profitToday.setText(Theme.rm(shop.todayProfit()));
        profitSub.setText("before expenses");

        double net = shop.weeklyNetProfit();
        netWeek.setText(Theme.rm(net));
        netWeek.setForeground(net < 0 ? Theme.DANGER : Theme.SUCCESS);
        netSub.setText("after " + Theme.rm(shop.getExpenseBook().totalExpenses(Shop.weekStart(), Shop.today())) + " expenses");

        Product[] risky = shop.getInventory().getAtRiskProducts();
        int expiring = 0;
        for (int i = 0; i < risky.length; i++) {
            if (risky[i] instanceof PerishableProduct
                    && (((PerishableProduct) risky[i]).isExpiringSoon() || ((PerishableProduct) risky[i]).isExpired())) {
                expiring++;
            }
        }
        attention.setText(risky.length + (risky.length == 1 ? " item" : " items"));
        attention.setForeground(risky.length > 0 ? Theme.DANGER : Theme.SUCCESS);
        attentionSub.setText(expiring + " expiring, " + (risky.length - expiring) + " to restock");

        list.removeAll();
        for (int i = 0; i < risky.length; i++) list.add(attentionRow(risky[i]));
        if (risky.length == 0) list.add(Theme.hint("Nothing to worry about today."));
        list.revalidate();
        list.repaint();

        chart.reload();
        chartTotal.setText("Total " + Theme.rm(chart.total()));
    }
}
