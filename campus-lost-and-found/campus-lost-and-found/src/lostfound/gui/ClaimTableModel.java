package lostfound.gui;

import lostfound.model.Claim;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/** Table model for claims. */
public class ClaimTableModel extends AbstractTableModel {

    private static final String[] COLUMNS =
            {"Claim ID", "Item", "Claimed by", "Date", "Status", "Admin remark"};

    private List<Claim> claims = new ArrayList<>();
    private Map<String, String> userNames = Collections.emptyMap();
    private Map<String, String> itemNames = Collections.emptyMap();

    public void setClaims(List<Claim> claims, Map<String, String> userNames,
                          Map<String, String> itemNames) {
        this.claims = new ArrayList<>(claims);
        this.userNames = userNames;
        this.itemNames = itemNames;
        fireTableDataChanged();
    }

    public Claim getClaimAt(int modelRow) {
        return claims.get(modelRow);
    }

    @Override
    public int getRowCount() {
        return claims.size();
    }

    @Override
    public int getColumnCount() {
        return COLUMNS.length;
    }

    @Override
    public String getColumnName(int column) {
        return COLUMNS[column];
    }

    @Override
    public Object getValueAt(int row, int col) {
        Claim c = claims.get(row);
        switch (col) {
            case 0: return c.getId();
            case 1: return c.getItemId() + " - " + itemNames.getOrDefault(c.getItemId(), "(deleted)");
            case 2: return userNames.getOrDefault(c.getClaimantId(), c.getClaimantId());
            case 3: return c.getClaimDate().toString();
            case 4: return c.getStatus().name();
            case 5: return c.getAdminRemark();
            default: return "";
        }
    }
}
