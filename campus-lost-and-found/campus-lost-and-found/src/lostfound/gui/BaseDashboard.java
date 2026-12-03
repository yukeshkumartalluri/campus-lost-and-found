package lostfound.gui;

import lostfound.exceptions.DatabaseException;
import lostfound.model.Item;
import lostfound.model.User;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Abstract parent window for both dashboards (inheritance in the GUI layer).
 * Builds the common header and tab area; subclasses only add their own tabs.
 * This is the Template Method pattern: the constructor calls buildTabs().
 */
public abstract class BaseDashboard extends JFrame {

    protected final AppContext ctx;
    protected final User user;
    protected final JTabbedPane tabs = new JTabbedPane();
    private final List<Refreshable> refreshables = new ArrayList<>();
    private final JLabel statusLabel = new JLabel();

    protected BaseDashboard(AppContext ctx, User user) {
        super("Campus Lost & Found - " + user.getDashboardTitle());
        this.ctx = ctx;
        this.user = user;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(UIStyle.BACKGROUND);
        setLayout(new BorderLayout());

        add(buildHeader(), BorderLayout.NORTH);
        tabs.setFont(UIStyle.BODY_BOLD);
        tabs.setBorder(BorderFactory.createEmptyBorder(8, 10, 4, 10));
        add(tabs, BorderLayout.CENTER);
        add(buildStatusBar(), BorderLayout.SOUTH);

        buildTabs();   // implemented by StudentDashboard / AdminDashboard

        // refresh a tab whenever the user switches to it
        tabs.addChangeListener(e -> {
            Component c = tabs.getSelectedComponent();
            if (c instanceof Refreshable) {
                ((Refreshable) c).refresh();
            }
        });
        refreshAll();
        setSize(1180, 740);
        setLocationRelativeTo(null);
    }

    /** Each dashboard decides which tabs it shows. */
    protected abstract void buildTabs();

    /** Colour of the header bar (students and admins look different). */
    protected abstract Color headerColor();

    protected void addTab(String title, JComponent panel) {
        tabs.addTab(title, panel);
        if (panel instanceof Refreshable) {
            refreshables.add((Refreshable) panel);
        }
    }

    public void refreshAll() {
        for (Refreshable r : refreshables) {
            r.refresh();
        }
        setStatus("Data source: " + ctx.getStore().getStorageName());
    }

    public void setStatus(String text) {
        statusLabel.setText("  " + text);
    }

    public JTabbedPane getTabs() {
        return tabs;
    }

    public AppContext getCtx() {
        return ctx;
    }

    public User getUser() {
        return user;
    }

    /** id -> name maps used by several tables. */
    public Map<String, String> userNames() {
        try {
            return ctx.auth().getUserNames();
        } catch (DatabaseException e) {
            Dialogs.error(this, e);
            return new HashMap<>();
        }
    }

    public Map<String, String> itemNames() {
        Map<String, String> map = new HashMap<>();
        try {
            for (Item i : ctx.items().search(null, null, null, null)) {
                map.put(i.getId(), i.getName());
            }
        } catch (DatabaseException e) {
            Dialogs.error(this, e);
        }
        return map;
    }

    private JPanel buildHeader() {
        JPanel h = new JPanel(new BorderLayout());
        h.setBackground(headerColor());
        h.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));

        JLabel title = new JLabel("Campus Lost & Found");
        title.setFont(UIStyle.TITLE);
        title.setForeground(Color.WHITE);
        JLabel sub = new JLabel(user.getDashboardTitle());
        sub.setFont(UIStyle.BODY);
        sub.setForeground(new Color(220, 230, 240));
        JPanel left = new JPanel(new BorderLayout());
        left.setOpaque(false);
        left.add(title, BorderLayout.NORTH);
        left.add(sub, BorderLayout.SOUTH);

        JLabel who = new JLabel(user.getName() + "  |  " + user.getRole() + "  |  " + user.getExtraInfo());
        who.setForeground(Color.WHITE);
        who.setFont(new Font("SansSerif", Font.PLAIN, 12));
        JButton logout = UIStyle.button("Logout", UIStyle.DANGER);
        logout.addActionListener(e -> logout());
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 6));
        right.setOpaque(false);
        right.add(who);
        right.add(logout);

        h.add(left, BorderLayout.WEST);
        h.add(right, BorderLayout.EAST);
        return h;
    }

    private JPanel buildStatusBar() {
        JPanel s = new JPanel(new BorderLayout());
        s.setBackground(new Color(233, 236, 241));
        s.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
        statusLabel.setFont(UIStyle.SMALL);
        statusLabel.setForeground(UIStyle.TEXT_MUTED);
        s.add(statusLabel, BorderLayout.WEST);
        return s;
    }

    private void logout() {
        if (Dialogs.confirm(this, "Log out of Campus Lost & Found?")) {
            lostfound.util.ActivityLogger.get().log(user.getEmail(), "Logged out");
            dispose();
            new LoginFrame(ctx).setVisible(true);
        }
    }
}
