package kedaipintar.gui;

import kedaipintar.ai.AdvisorService;
import kedaipintar.ai.RuleAdvisor;
import kedaipintar.data.Shop;
import kedaipintar.exceptions.AIServiceException;
import kedaipintar.model.Product;

import javax.swing.*;
import java.awt.*;
import java.awt.datatransfer.StringSelection;

/**
 * THE HERO SCREEN: Morning Briefing + Promo Post Writer.
 * AI calls run in the background (SwingWorker) so the window never freezes while waiting.
 * If the AI fails, AIServiceException is caught and RuleAdvisor's offline tips are shown instead.
 * Explained in the video by: Tayasir
 */
public class AdvisorPanel extends BasePanel {
    private final AdvisorService advisor;
    private final JTextArea output = new JTextArea();
    private final JComboBox<String> productBox = new JComboBox<>();
    private final JLabel status = new JLabel(" ");
    private final JButton briefingBtn = Theme.button("Get today's briefing", Theme.PURPLE);
    private final JButton promoBtn = Theme.button("Write promo post", Theme.WARNING);
    private final JButton copyBtn = Theme.button("Copy", Theme.TEXT_GREY);
    private Product[] products = new Product[0];

    public AdvisorPanel(Shop shop) {
        super(shop, "AI Advisor", "Your AI business partner reads your real sales, stock and expenses.");
        this.advisor = new AdvisorService(shop);

        JPanel actions = new JPanel(new GridLayout(1, 2, 14, 0));
        actions.setOpaque(false);

        JPanel brief = Theme.card(new BorderLayout(0, 8));
        JLabel bt = new JLabel("Morning Briefing");
        bt.setFont(Theme.HEAD);
        brief.add(bt, BorderLayout.NORTH);
        brief.add(Theme.hint("How this week went + the 3 most important things to do today."), BorderLayout.CENTER);
        JPanel bb = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        bb.setOpaque(false);
        bb.add(briefingBtn);
        brief.add(bb, BorderLayout.SOUTH);

        JPanel promo = Theme.card(new BorderLayout(0, 8));
        JLabel pt = new JLabel("Promo Post Writer (BM + English)");
        pt.setFont(Theme.HEAD);
        promo.add(pt, BorderLayout.NORTH);
        promo.add(productBox, BorderLayout.CENTER);
        JPanel pb = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        pb.setOpaque(false);
        pb.add(promoBtn);
        promo.add(pb, BorderLayout.SOUTH);

        actions.add(brief);
        actions.add(promo);
        body.add(actions, BorderLayout.NORTH);

        JPanel answer = Theme.card(new BorderLayout(0, 8));
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel at = new JLabel("Answer");
        at.setFont(Theme.HEAD);
        top.add(at, BorderLayout.WEST);
        top.add(copyBtn, BorderLayout.EAST);
        answer.add(top, BorderLayout.NORTH);
        output.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        output.setLineWrap(true);
        output.setWrapStyleWord(true);
        output.setEditable(false);
        output.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        output.setText("Press a button above. Answers are also saved to ai_log.txt.");
        answer.add(Theme.scroll(output), BorderLayout.CENTER);
        status.setFont(Theme.SMALL);
        status.setForeground(Theme.TEXT_GREY);
        answer.add(status, BorderLayout.SOUTH);
        body.add(answer, BorderLayout.CENTER);

        briefingBtn.addActionListener(e -> runAI(null));
        promoBtn.addActionListener(e -> {
            int i = productBox.getSelectedIndex();
            if (i >= 0 && i < products.length) runAI(products[i]);
        });
        copyBtn.addActionListener(e -> {
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(output.getText()), null);
            status.setText("Copied - paste it into WhatsApp or Instagram.");
        });
    }

    /** product == null -> Morning Briefing, otherwise -> promo post for that product. */
    private void runAI(Product product) {
        output.setText("");
        status.setForeground(Theme.TEXT_GREY);
        status.setText("Thinking... (this can take a few seconds)");
        briefingBtn.setEnabled(false);
        promoBtn.setEnabled(false);

        new SwingWorker<String, Void>() {
            private boolean offline = false;

            @Override
            protected String doInBackground() {
                try {
                    return product == null ? advisor.morningBriefing() : advisor.promoPost(product);
                } catch (AIServiceException ex) {
                    offline = true;            // fallback: the rest of the app keeps working
                    return "(" + ex.getMessage() + ")\n\n" + RuleAdvisor.basicTips(shop);
                }
            }

            @Override
            protected void done() {
                try {
                    output.setText(get());
                } catch (Exception ex) {
                    output.setText(RuleAdvisor.basicTips(shop));
                    offline = true;
                }
                output.setCaretPosition(0);
                if (offline) {
                    status.setForeground(Theme.DANGER);
                    status.setText("AI offline - showing basic tips from your data. Everything else still works.");
                } else {
                    status.setForeground(Theme.SUCCESS);
                    status.setText("Answer from AI - saved to ai_log.txt");
                }
                briefingBtn.setEnabled(true);
                promoBtn.setEnabled(true);
            }
        }.execute();
    }

    @Override
    public void refresh() {
        // rebuild the product list (at-risk products first, so promos for them are easy to pick)
        Product[] all = shop.getInventory().getAll();
        products = new Product[all.length];
        int k = 0;
        for (int i = 0; i < all.length; i++) if (all[i].isAtRisk()) products[k++] = all[i];
        for (int i = 0; i < all.length; i++) if (!all[i].isAtRisk()) products[k++] = all[i];
        productBox.removeAllItems();
        for (int i = 0; i < products.length; i++) {
            Product p = products[i];
            String tag = p.suggestDiscountPercent() > 0 ? "  (" + (int) p.suggestDiscountPercent() + "% off suggested)" : "";
            productBox.addItem(p.getId() + " - " + p.getName() + tag);
        }
    }
}
