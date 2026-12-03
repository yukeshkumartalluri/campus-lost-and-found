package lostfound.gui;

import lostfound.exceptions.DatabaseException;
import lostfound.exceptions.ItemNotAvailableException;
import lostfound.model.Category;
import lostfound.model.Item;
import lostfound.model.ItemStatus;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;
import java.util.Map;

/**
 * Search & filter screen. Used by BOTH dashboards; the buttons shown
 * depend on adminMode (claim for students, delete/close for admins).
 */
public class ItemBrowserPanel extends JPanel implements Refreshable {

    private static final String ANY = "All";

    private final BaseDashboard dash;
    private final boolean adminMode;

    private final JTextField keyword = new JTextField(18);
    private final JComboBox<String> typeBox = new JComboBox<>(new String[]{ANY, "LOST", "FOUND"});
    private final JComboBox<Object> categoryBox = new JComboBox<>();
    private final JComboBox<Object> statusBox = new JComboBox<>();
    private final JLabel countLabel = new JLabel();

    private final ItemTableModel model = new ItemTableModel();
    private final JTable table = new JTable(model);
    private final JTextArea details = new JTextArea();
    private Map<String, String> names;

    public ItemBrowserPanel(BaseDashboard dash, boolean adminMode) {
        this.dash = dash;
        this.adminMode = adminMode;
        setLayout(new BorderLayout(10, 10));
        setBackground(UIStyle.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        categoryBox.addItem(ANY);
        for (Category c : Category.values()) {
            categoryBox.addItem(c);
        }
        statusBox.addItem(ANY);
        for (ItemStatus s : ItemStatus.values()) {
            statusBox.addItem(s);
        }

        add(buildFilterBar(), BorderLayout.NORTH);

        UIStyle.styleTable(table);
        UIStyle.BadgeRenderer badge = new UIStyle.BadgeRenderer();
        table.getColumnModel().getColumn(1).setCellRenderer(badge);
        table.getColumnModel().getColumn(6).setCellRenderer(badge);
        int[] widths = {75, 60, 190, 115, 150, 85, 95, 100};
        for (int c = 0; c < widths.length; c++) {
            table.getColumnModel().getColumn(c).setPreferredWidth(widths[c]);
        }
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showDetails();
            }
        });

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                new JScrollPane(table), buildDetailsCard());
        split.setResizeWeight(0.75);
        split.setBorder(null);
        add(split, BorderLayout.CENTER);
    }

    private JPanel buildFilterBar() {
        JPanel bar = new JPanel(new BorderLayout(0, 6));
        bar.setBackground(Color.WHITE);
        bar.setBorder(UIStyle.cardBorder());
        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setOpaque(false);
        titleRow.add(UIStyle.heading(adminMode ? "Manage all reports" : "Browse lost & found items"),
                BorderLayout.WEST);
        countLabel.setForeground(UIStyle.TEXT_MUTED);
        countLabel.setFont(UIStyle.BODY_BOLD);
        titleRow.add(countLabel, BorderLayout.EAST);
        bar.add(titleRow, BorderLayout.NORTH);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        controls.setOpaque(false);
        controls.add(new JLabel("Search:"));
        controls.add(keyword);
        controls.add(new JLabel("  Type:"));
        controls.add(typeBox);
        controls.add(new JLabel("  Category:"));
        controls.add(categoryBox);
        controls.add(new JLabel("  Status:"));
        controls.add(statusBox);
        bar.add(controls, BorderLayout.CENTER);
        JButton clear = UIStyle.button("Clear", UIStyle.TEXT_MUTED);
        clear.addActionListener(e -> {
            keyword.setText("");
            typeBox.setSelectedIndex(0);
            categoryBox.setSelectedIndex(0);
            statusBox.setSelectedIndex(0);
        });
        controls.add(new JLabel("  "));
        controls.add(clear);

        // live filtering: lambda listeners on combos, anonymous class on the text field
        typeBox.addActionListener(e -> refresh());
        categoryBox.addActionListener(e -> refresh());
        statusBox.addActionListener(e -> refresh());
        keyword.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { refresh(); }
            @Override public void removeUpdate(DocumentEvent e) { refresh(); }
            @Override public void changedUpdate(DocumentEvent e) { refresh(); }
        });
        return bar;
    }

    private JPanel buildDetailsCard() {
        JPanel card = UIStyle.card();
        card.setPreferredSize(new Dimension(290, 400));
        card.add(UIStyle.heading("Item details"), BorderLayout.NORTH);
        details.setEditable(false);
        details.setLineWrap(true);
        details.setWrapStyleWord(true);
        details.setFont(UIStyle.BODY);
        details.setText("Select an item in the table to see its details.");
        card.add(new JScrollPane(details), BorderLayout.CENTER);

        JPanel buttons = new JPanel(new GridLayout(0, 1, 6, 6));
        buttons.setOpaque(false);
        JButton matches = UIStyle.button("Find possible matches", UIStyle.PRIMARY);
        matches.addActionListener(e -> findMatches());
        buttons.add(matches);
        if (adminMode) {
            JButton close = UIStyle.button("Mark as returned", UIStyle.SUCCESS);
            close.addActionListener(e -> markReturned());
            JButton reopen = UIStyle.button("Re-open report", UIStyle.WARNING);
            reopen.addActionListener(e -> reopen());
            JButton delete = UIStyle.button("Delete report", UIStyle.DANGER);
            delete.addActionListener(e -> delete());
            buttons.add(close);
            buttons.add(reopen);
            buttons.add(delete);
        } else {
            JButton claim = UIStyle.button("Claim this item", UIStyle.ACCENT);
            claim.addActionListener(e -> claim());
            buttons.add(claim);
        }
        card.add(buttons, BorderLayout.SOUTH);
        return card;
    }

    @Override
    public void refresh() {
        try {
            names = dash.userNames();
            String type = ANY.equals(typeBox.getSelectedItem()) ? null : (String) typeBox.getSelectedItem();
            Category cat = categoryBox.getSelectedItem() instanceof Category
                    ? (Category) categoryBox.getSelectedItem() : null;
            ItemStatus st = statusBox.getSelectedItem() instanceof ItemStatus
                    ? (ItemStatus) statusBox.getSelectedItem() : null;
            List<Item> list = dash.getCtx().items().search(keyword.getText(), type, cat, st);
            model.setItems(list, names);
            countLabel.setText(list.size() + " item(s)");
        } catch (DatabaseException e) {
            Dialogs.error(this, e);
        }
    }

    public void selectFirstRow() {
        if (table.getRowCount() > 0) {
            table.setRowSelectionInterval(0, 0);
        }
    }

    public void setKeyword(String text) {
        keyword.setText(text);
    }

    private Item selected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return null;
        }
        return model.getItemAt(table.convertRowIndexToModel(row));
    }

    private Item requireSelected() {
        Item i = selected();
        if (i == null) {
            Dialogs.info(this, "Please select an item in the table first.");
        }
        return i;
    }

    private void showDetails() {
        Item i = selected();
        if (i == null) {
            return;
        }
        details.setText(String.format(
                "%s  (%s)%n%n%s ITEM%n%nCategory:  %s%nLocation:  %s%nDate:  %s%nStatus:  %s%n%s%n"
                        + "Reported by:  %s%n%nDescription:%n%s",
                i.getName(), i.getId(), i.getType(), i.getCategory(), i.getLocation(), i.getDate(),
                i.getStatus(), i.getExtraDetail(),
                names.getOrDefault(i.getReporterId(), i.getReporterId()), i.getDescription()));
        details.setCaretPosition(0);
    }

    private void findMatches() {
        Item i = requireSelected();
        if (i == null) {
            return;
        }
        try {
            Dialogs.showMatches(this, i, dash.getCtx().items().findPossibleMatches(i), names);
        } catch (DatabaseException e) {
            Dialogs.error(this, e);
        }
    }

    private void claim() {
        Item i = requireSelected();
        if (i == null) {
            return;
        }
        ClaimDialog d = new ClaimDialog(dash, i);
        d.setVisible(true);
        if (d.isSubmitted()) {
            dash.refreshAll();
        }
    }

    private void markReturned() {
        Item i = requireSelected();
        if (i == null) {
            return;
        }
        try {
            dash.getCtx().items().markRecovered(dash.getUser(), i);
            dash.refreshAll();
        } catch (ItemNotAvailableException | DatabaseException e) {
            Dialogs.error(this, e);
        }
    }

    private void reopen() {
        Item i = requireSelected();
        if (i == null) {
            return;
        }
        try {
            dash.getCtx().items().changeStatus(dash.getUser(), i, ItemStatus.OPEN);
            dash.refreshAll();
        } catch (DatabaseException e) {
            Dialogs.error(this, e);
        }
    }

    private void delete() {
        Item i = requireSelected();
        if (i == null || !Dialogs.confirm(this, "Delete report " + i.getId() + " (" + i.getName()
                + ")?\nAny claims on this item will also be removed.")) {
            return;
        }
        try {
            dash.getCtx().items().deleteItem(dash.getUser(), i);
            details.setText("");
            dash.refreshAll();
        } catch (ItemNotAvailableException | DatabaseException e) {
            Dialogs.error(this, e);
        }
    }
}
