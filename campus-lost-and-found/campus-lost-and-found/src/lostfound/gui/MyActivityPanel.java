package lostfound.gui;

import lostfound.exceptions.DatabaseException;
import lostfound.exceptions.ItemNotAvailableException;
import lostfound.model.Item;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.Map;

/** Student tab: "My reports" and "My claims". */
public class MyActivityPanel extends JPanel implements Refreshable {

    private final BaseDashboard dash;
    private final ItemTableModel itemModel = new ItemTableModel();
    private final JTable itemTable = new JTable(itemModel);
    private final ClaimTableModel claimModel = new ClaimTableModel();
    private final JTable claimTable = new JTable(claimModel);

    public MyActivityPanel(BaseDashboard dash) {
        this.dash = dash;
        setLayout(new BorderLayout());
        setBackground(UIStyle.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        UIStyle.styleTable(itemTable);
        UIStyle.styleTable(claimTable);
        UIStyle.BadgeRenderer badge = new UIStyle.BadgeRenderer();
        itemTable.getColumnModel().getColumn(1).setCellRenderer(badge);
        itemTable.getColumnModel().getColumn(6).setCellRenderer(badge);
        claimTable.getColumnModel().getColumn(4).setCellRenderer(badge);
        claimTable.getColumnModel().getColumn(5).setPreferredWidth(320);

        JPanel reports = UIStyle.card();
        reports.add(UIStyle.heading("My reports"), BorderLayout.NORTH);
        reports.add(new JScrollPane(itemTable), BorderLayout.CENTER);
        JButton matches = UIStyle.button("Find possible matches", UIStyle.PRIMARY);
        matches.addActionListener(e -> findMatches());
        JButton recovered = UIStyle.button("I got it back - close report", UIStyle.SUCCESS);
        recovered.addActionListener(e -> markRecovered());
        JPanel b = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        b.setOpaque(false);
        b.add(matches);
        b.add(new javax.swing.JLabel("  "));
        b.add(recovered);
        reports.add(b, BorderLayout.SOUTH);

        JPanel claims = UIStyle.card();
        claims.add(UIStyle.heading("My claims"), BorderLayout.NORTH);
        claims.add(new JScrollPane(claimTable), BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, reports, claims);
        split.setResizeWeight(0.55);
        split.setBorder(null);
        add(split, BorderLayout.CENTER);
    }

    @Override
    public void refresh() {
        try {
            Map<String, String> names = dash.userNames();
            itemModel.setItems(dash.getCtx().items().getItemsReportedBy(dash.getUser().getId()), names);
            claimModel.setClaims(dash.getCtx().claims().getClaimsBy(dash.getUser().getId()),
                    names, dash.itemNames());
        } catch (DatabaseException e) {
            Dialogs.error(this, e);
        }
    }

    private Item selected() {
        int row = itemTable.getSelectedRow();
        if (row < 0) {
            Dialogs.info(this, "Select one of your reports first.");
            return null;
        }
        return itemModel.getItemAt(itemTable.convertRowIndexToModel(row));
    }

    private void findMatches() {
        Item i = selected();
        if (i == null) {
            return;
        }
        try {
            Dialogs.showMatches(this, i, dash.getCtx().items().findPossibleMatches(i), dash.userNames());
        } catch (DatabaseException e) {
            Dialogs.error(this, e);
        }
    }

    private void markRecovered() {
        Item i = selected();
        if (i == null) {
            return;
        }
        try {
            dash.getCtx().items().markRecovered(dash.getUser(), i);
            Dialogs.info(this, "Great! Report " + i.getId() + " is now closed.");
            dash.refreshAll();
        } catch (ItemNotAvailableException | DatabaseException e) {
            Dialogs.error(this, e);
        }
    }
}
