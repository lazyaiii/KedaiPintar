package kedaipintar;

import kedaipintar.data.Shop;
import kedaipintar.gui.LoginFrame;
import kedaipintar.gui.Theme;

import javax.swing.*;
import java.util.Scanner;

/**
 * Program entry point: load every .txt file (so the data from last time comes back),
 * then ask (with Scanner) whether to open the window or the text menu.
 * Run it from the project folder (the one that contains data/ and config.txt).
 */
public class Main {
    public static void main(String[] args) {
        Shop shop = new Shop();
        shop.loadAll();

        Scanner in = new Scanner(System.in);
        System.out.println("KedaiPintar - your AI business partner");
        System.out.println("1. Open the KedaiPintar window");
        System.out.println("2. Use the text menu");
        System.out.print("Choose 1 or 2: ");
        String choice = in.hasNextLine() ? in.nextLine().trim() : "1";

        if (choice.equals("2")) {
            new TextMenu(shop, in).run();
        } else {
            if (!choice.equals("1")) System.out.println("Opening the window.");
            SwingUtilities.invokeLater(() -> {
                Theme.install();
                new LoginFrame(shop).setVisible(true);
            });
        }
    }
}
