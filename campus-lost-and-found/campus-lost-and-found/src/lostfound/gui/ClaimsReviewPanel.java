package lostfound.gui;

import lostfound.exceptions.DatabaseException;
import lostfound.exceptions.InvalidInputException;
import lostfound.exceptions.ItemNotAvailableException;
import lostfound.model.Claim;
import lostfound.model.ClaimStatus;
import lostfound.model.Item;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Admin tab where claims are compared with the item and approved or rejected. */
public class ClaimsReviewPanel extends JPanel implements Refreshable {

    private final BaseDashboard dash;
    private final ClaimTableModel model = new ClaimTableModel();
    private final JTable table = new JTable(model);
    private final JCheckBox pendingOnly = new JCheckBox("Show pending claims only", true);
    private final JTextArea itemText = new JTextArea();
    private final JTextArea proofText = new JTextArea();
    private final JTextField remark = new JTextField(30);
    private Map<String, String> names;

    public ClaimsReviewPanel(BaseDashboard dash) {
        this.dash = dash;
        setLayout(new BorderLayout(10, 10));
        setBackground(UIStyle.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel top = UIStyle.card();
        top.add(UIStyle.heading("Verify ownership claims"), BorderLayout.WEST);
        pendingOnly.setOpaque(false);
        pendingOnly.setFont(UIStyle.BODY);
        pendingOnly.addActionListener(e -> refresh());
        top.add(pendingOnly, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        UIStyle.styleTable(table);
        table.getColumnModel().getColumn(4).setCellRenderer(new UIStyle.BadgeRenderer());
        table.getColumnModel().getColumn(1).setPreferredWidth(200);
        table.getColumnModel().getColumn(5).setPreferredWidth(260);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showSelected();
            }
        });

        JPanel compare = new JPanel(new GridLayout(1, 2, 10, 0));
        compare.setOpaque(false);
        compare.add(textCard("Item as reported by the finder", itemText));
        compare.add(textCard("Proof given by the claimant", proofText));

        JPanel decide = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        decide.setOpaque(false);
        decide.add(new JLabel("Remark / reason:"));
        remark.setFont(UIStyle.BODY);
        decide.add(remark);
        JButton approve = UIStyle.button("Approve claim", UIStyle.SUCCESS);
        JButton reject = UIStyle.button("Reject claim", UIStyle.DANGER);
        approve.addActionListener(e -> approve());
        reject.addActionListener(e -> reject());
        decide.add(approve);
        decide.add(reject);

        JPanel bottom = new JPanel(new BorderLayout(6, 6));
        bottom.setOpaque(false);
        bottom.add(compare, BorderLayout.CENTER);
        bottom.add(decide, BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(table), bottom);
        split.setResizeWeight(0.5);
        split.setBorder(null);
        add(split, BorderLayout.CENTER);
    }

    private JPanel textCard(String title, JTextArea area) {
        JPanel c = UIStyle.card();
        c.add(UIStyle.heading(title), BorderLayout.NORTH);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(UIStyle.BODY);
        c.add(new JScrollPane(area), BorderLayout.CENTER);
        return c;
    }

    @Override
    public void refresh() {
        try {
            names = dash.userNames();
            List<Claim> claims = dash.getCtx().claims().getAllClaims();
            if (pendingOnly.isSelected()) {
                claims = claims.stream().filter(c -> c.getStatus() == ClaimStatus.PENDING)
                        .collect(Collectors.toList());
            }
            model.setClaims(claims, names, dash.itemNames());
            itemText.setText("");
            proofText.setText("");
        } catch (DatabaseException e) {
            Dialogs.error(this, e);
        }
    }

    public void selectFirstRow() {
        if (table.getRowCount() > 0) {
            table.setRowSelectionInterval(0, 0);
        }
    }

    private Claim selected() {
        int row = table.getSelectedRow();
        return row < 0 ? null : model.getClaimAt(table.convertRowIndexToModel(row));
    }

    private void showSelected() {
        Claim c = selected();
        if (c == null) {
            return;
        }
        try {
            Item i = dash.getCtx().items().getItem(c.getItemId());
            itemText.setText(i == null ? "(item deleted)" : String.format(
                    "%s - %s%nFound at %s on %s%n%s%nReported by: %s%n%n%s",
                    i.getId(), i.getName(), i.getLocation(), i.getDate(), i.getExtraDetail(),
                    names.getOrDefault(i.getReporterId(), i.getReporterId()), i.getDescription()));
            proofText.setText(String.format("Claim %s by %s on %s%nStatus: %s%n%n\"%s\"",
                    c.getId(), names.getOrDefault(c.getClaimantId(), c.getClaimantId()),
                    c.getClaimDate(), c.getStatus(), c.getProof()));
        } catch (DatabaseException e) {
            Dialogs.error(this, e);
        }
    }

    private void approve() {
        Claim c = selected();
        if (c == null) {
            Dialogs.info(this, "Select a claim first.");
            return;
        }
        if (!Dialogs.confirm(this, "Approve " + c.getId() + "? The item will be marked RETURNED\n"
                + "and any other pending claims for it will be rejected.")) {
            return;
        }
        try {
            dash.getCtx().claims().approve(dash.getUser(), c, remark.getText());
            remark.setText("");
            dash.refreshAll();
        } catch (ItemNotAvailableException | DatabaseException e) {
            Dialogs.error(this, e);
        }
    }

    private void reject() {
        Claim c = selected();
        if (c == null) {
            Dialogs.info(this, "Select a claim first.");
            return;
        }
        try {
            dash.getCtx().claims().reject(dash.getUser(), c, remark.getText());
            remark.setText("");
            dash.refreshAll();
        } catch (ItemNotAvailableException | InvalidInputException | DatabaseException e) {
            Dialogs.error(this, e);
        }
    }
}
