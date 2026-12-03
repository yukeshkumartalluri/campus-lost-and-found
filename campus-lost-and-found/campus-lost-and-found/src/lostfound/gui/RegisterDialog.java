package lostfound.gui;

import lostfound.exceptions.DatabaseException;
import lostfound.exceptions.DuplicateUserException;
import lostfound.exceptions.InvalidInputException;
import lostfound.model.Student;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/** Modal dialog where a new student creates an account. */
public class RegisterDialog extends JDialog {

    private final AppContext ctx;
    private final LoginFrame owner;
    private final JTextField name = new JTextField(22);
    private final JTextField email = new JTextField(22);
    private final JTextField phone = new JTextField(22);
    private final JTextField roll = new JTextField(22);
    private final JPasswordField pw = new JPasswordField(22);
    private final JPasswordField pw2 = new JPasswordField(22);

    public RegisterDialog(LoginFrame owner, AppContext ctx) {
        super(owner, "Create student account", true);
        this.ctx = ctx;
        this.owner = owner;

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(16, 20, 8, 20));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 5, 5, 5);
        g.anchor = GridBagConstraints.WEST;
        g.fill = GridBagConstraints.HORIZONTAL;

        JLabel h = UIStyle.heading("Register as a student");
        g.gridx = 0; g.gridy = 0; g.gridwidth = 2;
        form.add(h, g);
        g.gridwidth = 1;

        addRow(form, g, 1, "Full name", name);
        addRow(form, g, 2, "Campus e-mail", email);
        addRow(form, g, 3, "Phone", phone);
        addRow(form, g, 4, "Roll number", roll);
        addRow(form, g, 5, "Password", pw);
        addRow(form, g, 6, "Confirm password", pw2);

        JLabel rule = new JLabel("Password: 6+ characters with letters and numbers");
        rule.setFont(UIStyle.SMALL);
        rule.setForeground(UIStyle.TEXT_MUTED);
        g.gridx = 1; g.gridy = 7;
        form.add(rule, g);

        JButton create = UIStyle.button("Create account", UIStyle.ACCENT);
        JButton cancel = UIStyle.button("Cancel", UIStyle.TEXT_MUTED);
        create.addActionListener(e -> register());
        cancel.addActionListener(e -> dispose());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.setBackground(Color.WHITE);
        buttons.add(cancel);
        buttons.add(create);

        getContentPane().setBackground(Color.WHITE);
        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(owner);
    }

    private void addRow(JPanel p, GridBagConstraints g, int row, String label, JComponent field) {
        g.gridx = 0; g.gridy = row; g.weightx = 0;
        JLabel l = new JLabel(label);
        l.setFont(UIStyle.BODY_BOLD);
        p.add(l, g);
        g.gridx = 1; g.weightx = 1;
        field.setFont(UIStyle.BODY);
        p.add(field, g);
    }

    private void register() {
        try {
            Student s = ctx.auth().registerStudent(name.getText(), email.getText(), phone.getText(),
                    roll.getText(), new String(pw.getPassword()), new String(pw2.getPassword()));
            Dialogs.info(this, "Account created for " + s.getName() + ". You can now log in.");
            owner.prefill(s.getEmail());
            dispose();
        } catch (InvalidInputException | DatabaseException | DuplicateUserException ex) {
            Dialogs.error(this, ex);
        }
    }
}
