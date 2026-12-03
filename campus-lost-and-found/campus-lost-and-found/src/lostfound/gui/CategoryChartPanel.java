package lostfound.gui;

import lostfound.model.Category;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.EnumMap;
import java.util.Map;

/**
 * Horizontal bar chart drawn by hand with Java2D (overrides paintComponent).
 * Shows how many items were reported in each category.
 */
public class CategoryChartPanel extends JPanel {

    private Map<Category, Integer> data = new EnumMap<>(Category.class);

    public CategoryChartPanel() {
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(420, 260));
    }

    public void setData(Map<Category, Integer> data) {
        this.data = data;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setFont(UIStyle.BODY);
        FontMetrics fm = g2.getFontMetrics();

        int max = 1;
        for (int v : data.values()) {
            max = Math.max(max, v);
        }
        int labelWidth = 170;
        int top = 8;
        int rows = Category.values().length;
        int rowH = Math.max(18, (getHeight() - top * 2) / rows);
        int barMax = getWidth() - labelWidth - 50;

        int y = top;
        for (Category c : Category.values()) {
            int v = data.getOrDefault(c, 0);
            g2.setColor(UIStyle.TEXT_MUTED);
            g2.drawString(c.toString(), 6, y + rowH / 2 + fm.getAscent() / 2 - 2);
            int w = (int) ((double) v / max * barMax);
            g2.setColor(UIStyle.PRIMARY_LIGHT);
            g2.fillRoundRect(labelWidth, y + 3, barMax, rowH - 6, 6, 6);
            g2.setColor(v > 0 ? UIStyle.ACCENT : UIStyle.PRIMARY_LIGHT);
            g2.fillRoundRect(labelWidth, y + 3, Math.max(w, 0), rowH - 6, 6, 6);
            g2.setColor(UIStyle.PRIMARY);
            g2.drawString(String.valueOf(v), labelWidth + barMax + 8, y + rowH / 2 + fm.getAscent() / 2 - 2);
            y += rowH;
        }
    }
}
