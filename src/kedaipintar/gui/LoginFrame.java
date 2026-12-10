package kedaipintar.gui;

import kedaipintar.data.Shop;
import kedaipintar.exceptions.LoginFailedException;
import kedaipintar.model.User;

import javax.swing.*;
import java.awt.*;

/**
 * First screen. Username + password -> Shop.login() -> opens MainFrame.
 * A wrong login throws LoginFailedException, which is caught here and shown in a pop-up.
 * Explained in the video by: Arisya
 */
public class LoginFrame extends JFrame {
    private final Shop shop;
    private final JTextField userField = Theme.field(16);
    private final JPasswordField passField = new JPasswordField(16);

    public LoginFrame(Shop shop) {
        this.shop = shop;
        setTitle("KedaiPintar - Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(760, 440);
        setResizable(false);
        setLocationRelativeTo(null);

        // ---- left: brand panel ----
        JPanel brand = new JPanel(new GridBagLayout());
        brand.setBackground(Theme.PRIMARY);
        brand.setPreferredSize(new Dimension(330, 0));
        JPanel brandText = new JPanel(new GridLayout(0, 1, 0, 6));
        brandText.setOpaque(false);
        JLabel logo = new JLabel("KedaiPintar");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 34));
        logo.setForeground(Color.WHITE);
        JLabel tag1 = new JLabel("Your AI business partner.");
        tag1.setFont(Theme.HEAD);
        tag1.setForeground(new Color(0xC9D6EE));
        JLabel tag2 = new JLabel("Restock smarter. Waste less. Earn more.");
        tag2.setFont(Theme.SMALL);
        tag2.setForeground(new Color(0xC9D6EE));
        brandText.add(logo);
        brandText.add(tag1);
        brandText.add(tag2);
        brand.add(brandText);

        // ---- right: login form ----
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0; c.fill = GridBagConstraints.HORIZONTAL; c.insets = new Insets(4, 0, 4, 0);

        JLabel welcome = new JLabel("Welcome back");
        welcome.setFont(Theme.TITLE);
        welcome.setForeground(Theme.PRIMARY);
        c.gridy = 0; form.add(welcome, c);
        c.gridy = 1; form.add(Theme.hint("Log in to manage your shop"), c);
        c.gridy = 2; c.insets = new Insets(18, 0, 4, 0); form.add(new JLabel("Username"), c);
        c.gridy = 3; c.insets = new Insets(0, 0, 4, 0); form.add(userField, c);
        c.gridy = 4; c.insets = new Insets(10, 0, 4, 0); form.add(new JLabel("Password"), c);
        passField.setBorder(userField.getBorder());
        c.gridy = 5; c.insets = new Insets(0, 0, 4, 0); form.add(passField, c);
        JButton loginBtn = Theme.button("Log in");
        c.gridy = 6; c.insets = new Insets(20, 0, 4, 0); form.add(loginBtn, c);
        c.gridy = 7; c.insets = new Insets(10, 0, 0, 0);
        form.add(Theme.hint("Demo: owner / owner123   or   ali / ali123"), c);

        add(brand, BorderLayout.WEST);
        add(form, BorderLayout.CENTER);

        loginBtn.addActionListener(e -> doLogin());
        passField.addActionListener(e -> doLogin());   // Enter key also logs in
        userField.addActionListener(e -> passField.requestFocus());
        getRootPane().setDefaultButton(loginBtn);
    }

    private void doLogin() {
        try {
            User u = shop.login(userField.getText().trim(), new String(passField.getPassword()));
            new MainFrame(shop, u).setVisible(true);
            dispose();
        } catch (LoginFailedException ex) {
            passField.setText("");
            Theme.showError(this, ex);
        }
    }
}
