package lostfound.gui;

import lostfound.exceptions.AuthenticationException;
import lostfound.exceptions.DatabaseException;
import lostfound.exceptions.InvalidInputException;
import lostfound.exceptions.ItemNotAvailableException;
import lostfound.model.Item;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JLabel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.util.List;
import java.util.Map;

/** Shared message boxes. Shows a different title/icon for each exception type. */
public final class Dialogs {

    private Dialogs() { }

    public static void error(Component parent, Exception e) {
        String title;
        int type;
        if (e instanceof InvalidInputException) {
            title = "Please check your input";
            type = JOptionPane.WARNING_MESSAGE;
        } else if (e instanceof ItemNotAvailableException) {
            title = "Action not allowed";
            type = JOptionPane.WARNING_MESSAGE;
        } else if (e instanceof AuthenticationException) {
            title = "Login failed";
            type = JOptionPane.ERROR_MESSAGE;
        } else if (e instanceof DatabaseException) {
            title = "Database error";
            type = JOptionPane.ERROR_MESSAGE;
        } else {
            title = "Error";
            type = JOptionPane.ERROR_MESSAGE;
        }
        String msg = e.getMessage();
        if (e instanceof DatabaseException && e.getCause() != null) {
            msg += "\n\nDetails: " + e.getCause().getMessage();
        }
        JOptionPane.showMessageDialog(parent, msg, title, type);
    }

    public static void info(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Campus Lost & Found",
                JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirm(Component parent, String message) {
        return JOptionPane.showConfirmDialog(parent, message, "Please confirm",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    /** Shows the result of the matching algorithm. */
    public static void showMatches(Component parent, Item target, List<Item> matches,
                                   Map<String, String> names) {
        if (matches.isEmpty()) {
            info(parent, "No possible matches yet for \"" + target.getName() + "\".\n"
                    + "We will keep checking as new items are reported.");
            return;
        }
        DefaultListModel<String> model = new DefaultListModel<>();
        for (Item m : matches) {
            model.addElement(String.format("%s  |  %s %s  |  %s  |  %s  |  %s", m.getId(), m.getType(),
                    m.getName(), m.getLocation(), m.getDate(), m.getExtraDetail()));
        }
        JList<String> list = new JList<>(model);
        list.setFont(UIStyle.BODY);
        JPanel p = new JPanel(new BorderLayout(6, 6));
        JLabel l = new JLabel("<html><b>" + matches.size() + " possible match(es)</b> for "
                + target.getType().toLowerCase() + " item \"" + target.getName()
                + "\" (same category, shared keywords):</html>");
        l.setBorder(BorderFactory.createEmptyBorder(0, 0, 4, 0));
        p.add(l, BorderLayout.NORTH);
        JScrollPane sp = new JScrollPane(list);
        sp.setPreferredSize(new Dimension(620, 140));
        p.add(sp, BorderLayout.CENTER);
        JOptionPane.showMessageDialog(parent, p, "Possible matches", JOptionPane.INFORMATION_MESSAGE);
    }
}
