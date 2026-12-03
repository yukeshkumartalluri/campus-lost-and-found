package lostfound.gui;

import lostfound.exceptions.AuthenticationException;
import lostfound.exceptions.DatabaseException;
import lostfound.interfaces.Manageable;
import lostfound.model.User;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/** First screen: login for students and admins, link to registration. */
public class LoginFrame extends JFrame {

    private final AppContext ctx;
    private final JTextField emailField = new JTextField(22);
    private final JPasswordField passwordField = new JPasswordField(22);

    public LoginFrame(AppContext ctx) {
        super("Campus Lost & Found - Login");
        this.ctx = ctx;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new GridLayout(1, 2));
        add(buildBrandPanel());
        add(buildFormPanel());
        setSize(860, 500);
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private JPanel buildBrandPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(UIStyle.PRIMARY);
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.insets = new Insets(6, 30, 6, 30);
        g.anchor = GridBagConstraints.WEST;

        JLabel icon = new JLabel("?!");
        icon.setFont(new Font("SansSerif", Font.BOLD, 54));
        icon.setForeground(new Color(128, 203, 196));
        JLabel title = new JLabel("<html>Campus<br>Lost &amp; Found</html>");
        title.setFont(new Font("SansSerif", Font.BOLD, 32));
        title.setForeground(Color.WHITE);
        JLabel sub = new JLabel("<html>Report it. Find it. Claim it.<br><br>"
                + "One place for every lost wallet, ID card,<br>charger and key on campus.</html>");
        sub.setFont(UIStyle.BODY);
        sub.setForeground(new Color(200, 214, 232));

        g.gridy = 0; p.add(icon, g);
        g.gridy = 1; p.add(title, g);
        g.gridy = 2; p.add(sub, g);
        return p;
    }

    private JPanel buildFormPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Color.WHITE);
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(4, 40, 4, 40);

        JLabel h = new JLabel("Sign in");
        h.setFont(UIStyle.TITLE);
        h.setForeground(UIStyle.PRIMARY);
        JLabel hint = new JLabel("Use your campus e-mail address");
        hint.setFont(UIStyle.BODY);
        hint.setForeground(UIStyle.TEXT_MUTED);

        styleField(emailField);
        styleField(passwordField);

        JButton login = UIStyle.button("Login", UIStyle.PRIMARY);
        login.addActionListener(e -> doLogin());
        passwordField.addActionListener(e -> doLogin());   // Enter key logs in

        JLabel register = new JLabel("New student? Create an account", SwingConstants.CENTER);
        register.setForeground(UIStyle.ACCENT);
        register.setFont(UIStyle.BODY_BOLD);
        register.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        register.addMouseListener(new MouseAdapter() {      // anonymous inner class
            @Override
            public void mouseClicked(MouseEvent e) {
                new RegisterDialog(LoginFrame.this, ctx).setVisible(true);
            }
        });

        JLabel demo = new JLabel("<html><center>Demo: admin@campus.edu / Admin@123<br>"
                + "rachit@campus.edu / Student@123</center></html>", SwingConstants.CENTER);
        demo.setFont(UIStyle.SMALL);
        demo.setForeground(UIStyle.TEXT_MUTED);

        int y = 0;
        g.gridy = y++; p.add(h, g);
        g.gridy = y++; p.add(hint, g);
        g.insets = new Insets(14, 40, 2, 40);
        g.gridy = y++; p.add(label("E-mail"), g);
        g.insets = new Insets(2, 40, 4, 40);
        g.gridy = y++; p.add(emailField, g);
        g.insets = new Insets(8, 40, 2, 40);
        g.gridy = y++; p.add(label("Password"), g);
        g.insets = new Insets(2, 40, 4, 40);
        g.gridy = y++; p.add(passwordField, g);
        g.insets = new Insets(16, 40, 4, 40);
        g.gridy = y++; p.add(login, g);
        g.insets = new Insets(10, 40, 4, 40);
        g.gridy = y++; p.add(register, g);
        g.gridy = y; p.add(demo, g);
        return p;
    }

    private JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(UIStyle.BODY_BOLD);
        return l;
    }

    private void styleField(JTextField f) {
        f.setFont(UIStyle.BODY);
        f.setPreferredSize(new Dimension(260, 34));
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIStyle.BORDER),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)));
    }

    public void prefill(String email) {
        emailField.setText(email);
        passwordField.requestFocusInWindow();
    }

    private void doLogin() {
        try {
            User user = ctx.auth().login(emailField.getText(), new String(passwordField.getPassword()));
            dispose();
            // polymorphism + interface check decides which dashboard to open
            BaseDashboard dash = (user instanceof Manageable)
                    ? new AdminDashboard(ctx, user)
                    : new StudentDashboard(ctx, user);
            dash.setVisible(true);
        } catch (AuthenticationException | DatabaseException ex) {   // multi-catch
            passwordField.setText("");
            Dialogs.error(this, ex);
        }
    }
}
