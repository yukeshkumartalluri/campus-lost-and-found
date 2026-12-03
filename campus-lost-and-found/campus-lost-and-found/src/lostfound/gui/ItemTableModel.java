package lostfound.gui;

import lostfound.model.Item;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/** Table model that shows a list of Item objects in a JTable. */
public class ItemTableModel extends AbstractTableModel {

    private static final String[] COLUMNS =
            {"ID", "Type", "Item", "Category", "Location", "Date", "Status", "Reported by"};

    private List<Item> items = new ArrayList<>();
    private Map<String, String> userNames = Collections.emptyMap();

    public void setItems(List<Item> items, Map<String, String> userNames) {
        this.items = new ArrayList<>(items);
        this.userNames = userNames;
        fireTableDataChanged();
    }

    public Item getItemAt(int modelRow) {
        return items.get(modelRow);
    }

    @Override
    public int getRowCount() {
        return items.size();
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
        Item i = items.get(row);
        switch (col) {
            case 0: return i.getId();
            case 1: return i.getType();
            case 2: return i.getName();
            case 3: return i.getCategory().toString();
            case 4: return i.getLocation();
            case 5: return i.getDate().toString();
            case 6: return i.getStatus().toString();
            case 7: return userNames.getOrDefault(i.getReporterId(), i.getReporterId());
            default: return "";
        }
    }
}
