package kedaipintar.gui;

import kedaipintar.data.Shop;

import javax.swing.*;
import java.awt.*;

/**
 * Abstract parent of every screen. Gives each screen the same header and padding.
 * Each subclass overrides refresh() to reload its own data -> MainFrame just calls
 * panel.refresh() without knowing which screen it is (polymorphism example #3).
 * Explained in the video by: Arisya
 */
public abstract class BasePanel extends JPanel {
    protected final Shop shop;
    protected final JPanel body = new JPanel(new BorderLayout(14, 14));

    public BasePanel(Shop shop, String title, String subtitle) {
        this.shop = shop;
        setLayout(new BorderLayout(0, 16));
        setBackground(Theme.BG);
        setBorder(BorderFactory.createEmptyBorder(22, 26, 22, 26));

        JPanel header = new JPanel(new GridLayout(2, 1));
        header.setOpaque(false);
        header.add(Theme.title(title));
        header.add(Theme.hint(subtitle));
        add(header, BorderLayout.NORTH);

        body.setOpaque(false);
        add(body, BorderLayout.CENTER);
    }

    /** Reload this screen's data from the Shop. Called every time the screen is opened. */
    public abstract void refresh();
}
