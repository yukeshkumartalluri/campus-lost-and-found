package lostfound.gui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;

/** Central place for colours, fonts and small factory methods for styled widgets. */
public final class UIStyle {

    public static final Color PRIMARY = new Color(31, 58, 95);
    public static final Color PRIMARY_LIGHT = new Color(232, 238, 247);
    public static final Color ACCENT = new Color(0, 137, 123);
    public static final Color DANGER = new Color(198, 40, 40);
    public static final Color WARNING = new Color(239, 108, 0);
    public static final Color SUCCESS = new Color(46, 125, 50);
    public static final Color BACKGROUND = new Color(246, 248, 251);
    public static final Color BORDER = new Color(214, 220, 229);
    public static final Color TEXT_MUTED = new Color(96, 108, 124);

    public static final Font TITLE = new Font("SansSerif", Font.BOLD, 22);
    public static final Font HEADING = new Font("SansSerif", Font.BOLD, 15);
    public static final Font BODY = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font BODY_BOLD = new Font("SansSerif", Font.BOLD, 13);
    public static final Font SMALL = new Font("SansSerif", Font.PLAIN, 11);

    private UIStyle() { }

    public static JButton button(String text, Color bg) {
        JButton b = new JButton(text);
        b.setFont(BODY_BOLD);
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        return b;
    }

    public static JLabel heading(String text) {
        JLabel l = new JLabel(text);
        l.setFont(HEADING);
        l.setForeground(PRIMARY);
        return l;
    }

    public static Border cardBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(12, 14, 12, 14));
    }

    public static JPanel card() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBackground(Color.WHITE);
        p.setBorder(cardBorder());
        return p;
    }

    /** Small coloured "stat" card used on the dashboards. */
    public static JPanel statCard(String label, String value, Color color) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 5, 0, 0, color),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER),
                        BorderFactory.createEmptyBorder(10, 14, 10, 14))));
        JLabel v = new JLabel(value);
        v.setFont(new Font("SansSerif", Font.BOLD, 26));
        v.setForeground(color);
        JLabel l = new JLabel(label);
        l.setFont(BODY);
        l.setForeground(TEXT_MUTED);
        p.add(v, BorderLayout.CENTER);
        p.add(l, BorderLayout.SOUTH);
        p.setPreferredSize(new Dimension(170, 84));
        return p;
    }

    public static void styleTable(JTable t) {
        t.setFont(BODY);
        t.setRowHeight(26);
        t.setGridColor(BORDER);
        t.setShowVerticalLines(false);
        t.setSelectionBackground(PRIMARY_LIGHT);
        t.setSelectionForeground(Color.BLACK);
        t.setAutoCreateRowSorter(true);
        t.setFillsViewportHeight(true);
        JTableHeader h = t.getTableHeader();
        h.setFont(BODY_BOLD);
        h.setBackground(PRIMARY);
        h.setForeground(Color.WHITE);
        h.setReorderingAllowed(false);
        ((DefaultTableCellRenderer) h.getDefaultRenderer()).setHorizontalAlignment(SwingConstants.LEFT);
    }

    /** Colours the Status / Type columns. */
    public static class BadgeRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean sel,
                                                       boolean focus, int row, int col) {
            JLabel c = (JLabel) super.getTableCellRendererComponent(table, value, sel, focus, row, col);
            String v = String.valueOf(value);
            c.setFont(BODY_BOLD);
            switch (v) {
                case "LOST":
                case "REJECTED":
                    c.setForeground(DANGER);
                    break;
                case "FOUND":
                case "Returned":
                case "APPROVED":
                    c.setForeground(SUCCESS);
                    break;
                case "Claim Pending":
                case "PENDING":
                    c.setForeground(WARNING);
                    break;
                default:
                    c.setForeground(PRIMARY);
            }
            return c;
        }
    }
}
