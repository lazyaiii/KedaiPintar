package kedaipintar.ai;

import kedaipintar.data.Shop;
import kedaipintar.model.Product;

/**
 * OFFLINE FALLBACK. When AIHelper throws AIServiceException, the GUI calls this instead,
 * so the owner still gets useful tips without the AI. No internet needed.
 * Explained in the video by: Tayasir
 */
public class RuleAdvisor {

    public static String basicTips(Shop shop) {
        StringBuilder t = new StringBuilder();
        t.append("AI is offline right now - here are basic tips from your data instead:\n\n");

        Product[] risky = shop.getInventory().getAtRiskProducts();
        int n = 1;
        for (int i = 0; i < risky.length && n <= 5; i++) {
            Product p = risky[i];
            t.append(n).append(". ").append(p.getName()).append(": ").append(p.getRiskReason());
            if (p.suggestDiscountPercent() > 0) {
                t.append(" -> try ").append((int) p.suggestDiscountPercent()).append("% off today");
            } else if (p.isLowStock()) {
                t.append(" -> restock soon");
            }
            t.append("\n");
            n++;
        }
        if (n == 1) t.append("Everything looks fine: no low stock and nothing expiring soon.\n");

        double net = shop.weeklyNetProfit();
        t.append("\nThis week after expenses: RM").append(String.format("%.2f", net))
         .append(net < 0 ? "  (loss - check your biggest expenses)" : "  (profit)");
        return t.toString();
    }
}
