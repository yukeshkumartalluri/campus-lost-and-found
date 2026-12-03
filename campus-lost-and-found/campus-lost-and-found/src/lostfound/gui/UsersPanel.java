package lostfound.gui;

import lostfound.exceptions.DatabaseException;
import lostfound.model.Item;
import lostfound.model.User;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Admin tab listing every registered account. */
public class UsersPanel extends JPanel implements Refreshable {

    private final BaseDashboard dash;
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"User ID", "Name", "E-mail", "Role", "Roll no. / Designation", "Phone", "Reports"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;   // read-only table
        }
    };

    public UsersPanel(BaseDashboard dash) {
        this.dash = dash;
        setLayout(new BorderLayout());
        setBackground(UIStyle.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JTable table = new JTable(model);
        UIStyle.styleTable(table);
        table.getColumnModel().getColumn(3).setCellRenderer(new UIStyle.BadgeRenderer());
        JPanel card = UIStyle.card();
        card.add(UIStyle.heading("Registered users"), BorderLayout.NORTH);
        card.add(new JScrollPane(table), BorderLayout.CENTER);
        add(card, BorderLayout.CENTER);
    }

    @Override
    public void refresh() {
        try {
            Map<String, Integer> reportCount = new HashMap<>();
            for (Item i : dash.getCtx().items().search(null, null, null, null)) {
                reportCount.merge(i.getReporterId(), 1, Integer::sum);
            }
            List<User> users = dash.getCtx().auth().getAllUsers();
            model.setRowCount(0);
            for (User u : users) {
                model.addRow(new Object[]{u.getId(), u.getName(), u.getEmail(), u.getRole(),
                        u.getExtraInfo(), u.getPhone(), reportCount.getOrDefault(u.getId(), 0)});
            }
        } catch (DatabaseException e) {
            Dialogs.error(this, e);
        }
    }
}
