package kedaipintar.ai;

import kedaipintar.data.*;
import kedaipintar.exceptions.AIServiceException;
import kedaipintar.model.*;

import java.time.LocalDate;

/**
 * Turns the shop's real data into prompts, and asks AIHelper.
 * Feature A: Morning Briefing.   Feature B: Promo Post Writer.
 * Explained in the video by: Tayasir
 */
public class AdvisorService {
    private final AIHelper ai = new AIHelper();
    private final Shop shop;

    public AdvisorService(Shop shop) {
        this.shop = shop;
    }

    /** Feature A: summary of the last 7 days + exactly 3 actions for today. */
    public String morningBriefing() throws AIServiceException {
        String reply = ai.ask(buildBriefingPrompt());
        if (reply.startsWith("Line 1:")) reply = reply.substring(7).trim();   // safety: remove a stray label
        return reply;
    }

    /** Feature B: short WhatsApp/Instagram promo post in Bahasa Melayu AND English. */
    public String promoPost(Product p) throws AIServiceException {
        String prompt = "Write a short, friendly WhatsApp promo post for a small Malaysian shop.\n"
                + "Product: " + p.getName() + " (" + p.getCategory() + ")\n"
                + "Normal price: RM" + String.format("%.2f", p.getSellPrice()) + "\n";
        double disc = p.suggestDiscountPercent();
        if (disc > 0) {
            prompt += "Promo: " + (int) disc + "% off today only, price RM"
                    + String.format("%.2f", p.getSellPrice() * (100 - disc) / 100) + "\n";
        }
        prompt += "Write it twice: first in Bahasa Melayu, then in English. "
                + "Max 3 lines each, no hashtags. Plain text only: no emojis, no markdown, "
                + "no ** or # symbols. Put a blank line between the two versions.";
        return cleanText(ai.ask(prompt));
    }

    /** Removes markdown symbols and emojis (Swing shows emojis as empty boxes). */
    private String cleanText(String s) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '*' || c == '#' || c == '_') continue;                 // markdown
            if (Character.isSurrogate(c)) continue;                          // most emojis
            if (c >= 0x2600 && c <= 0x27BF) continue;                        // symbols like sun, check marks
            if (c == 0xFE0F || c == 0x200D) continue;                        // emoji joiners
            out.append(c);
        }
        return out.toString().trim();
    }

    /** Puts the numbers the AI needs into one prompt. Public so we can show it in the video. */
    public String buildBriefingPrompt() {
        String today = Shop.today();
        String weekStart = LocalDate.now().minusDays(6).toString();
        Inventory inv = shop.getInventory();
        SalesBook sb = shop.getSalesBook();
        ExpenseBook eb = shop.getExpenseBook();

        StringBuilder p = new StringBuilder();
        p.append("Here is my shop's data for the last 7 days (").append(weekStart).append(" to ").append(today).append(").\n");
        p.append("Total sales: RM").append(String.format("%.2f", sb.totalSales(weekStart, today))).append("\n");
        p.append("Gross profit: RM").append(String.format("%.2f", sb.totalProfit(weekStart, today))).append("\n");
        p.append("Expenses: RM").append(String.format("%.2f", eb.totalExpenses(weekStart, today))).append("\n");

        // expenses per category, this week vs the week before (so the AI can spot rising costs)
        String prevStart = LocalDate.now().minusDays(13).toString();
        String prevEnd = LocalDate.now().minusDays(7).toString();
        p.append("Expenses by category (this week vs last week):\n");
        for (int i = 0; i < ExpenseBook.CATEGORIES.length; i++) {
            String cat = ExpenseBook.CATEGORIES[i];
            double now = eb.totalForCategory(cat, weekStart, today);
            double before = eb.totalForCategory(cat, prevStart, prevEnd);
            if (now > 0 || before > 0) {
                p.append("- ").append(cat).append(": RM").append(String.format("%.2f", now))
                 .append(" vs RM").append(String.format("%.2f", before)).append("\n");
            }
        }
        p.append("\n");

        p.append("Products (name | units sold this week | stock left | price RM | note):\n");
        Product[] all = inv.getAll();
        for (int i = 0; i < all.length; i++) {
            Product pr = all[i];
            p.append("- ").append(pr.getName())
             .append(" | ").append(sb.unitsSold(pr.getId(), weekStart, today))
             .append(" | ").append(pr.getQuantity())
             .append(" | ").append(String.format("%.2f", pr.getSellPrice()))
             .append(" | ").append(pr.isAtRisk() ? pr.getRiskReason() : "ok")
             .append("\n");
        }

        p.append("\nReply in this exact shape:\n")
         .append("First, one sentence on how this week went (profit or loss, in RM). Do not write a label like \"Line 1:\".\n")
         .append("Then exactly 3 numbered actions for today, most important first. ")
         .append("Each action must name a product or expense and use the numbers above ")
         .append("(what to restock, what to discount before it expires, what cost to check). ")
         .append("Keep each action under 25 words. ")
         .append("Only quote numbers that appear in the data above - do not calculate new totals or values.");
        return p.toString();
    }
}
