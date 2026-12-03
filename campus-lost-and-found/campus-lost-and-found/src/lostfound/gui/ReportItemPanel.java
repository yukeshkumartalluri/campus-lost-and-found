package lostfound.gui;

import lostfound.exceptions.DatabaseException;
import lostfound.exceptions.InvalidInputException;
import lostfound.model.Category;
import lostfound.model.Item;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.util.List;

/** Form used by students to report a lost or a found item. */
public class ReportItemPanel extends JPanel {

    private static final String[] CAMPUS_PLACES = {
            "Main Library, 2nd floor", "Library reading room", "Cafeteria", "Lecture Hall 1",
            "Lecture Hall 3", "Block A, Room 112", "Block C, Lab 204", "Sports Complex",
            "Hostel common room", "Parking lot B", "Auditorium", "Bus stop"};
    private static final String[] KEPT_AT = {
            "Security Office", "Library Desk", "Hostel Warden", "Admin Block Reception", "With me"};

    private final BaseDashboard dash;
    private final JRadioButton lostRadio = new JRadioButton("I LOST something", true);
    private final JRadioButton foundRadio = new JRadioButton("I FOUND something");
    private final JTextField name = new JTextField(28);
    private final JComboBox<Category> category = new JComboBox<>(Category.values());
    private final JTextArea description = new JTextArea(4, 28);
    private final JComboBox<String> location = new JComboBox<>(CAMPUS_PLACES);
    private final JTextField date = new JTextField(LocalDate.now().toString(), 12);
    private final JLabel extraLabel = new JLabel();
    private final JTextField reward = new JTextField(12);
    private final JComboBox<String> keptAt = new JComboBox<>(KEPT_AT);
    private final JPanel extraHolder = new JPanel(new BorderLayout());

    public ReportItemPanel(BaseDashboard dash) {
        this.dash = dash;
        setLayout(new BorderLayout());
        setBackground(UIStyle.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JPanel card = UIStyle.card();
        card.add(UIStyle.heading("Report a lost or found item"), BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 6, 6, 6);
        g.anchor = GridBagConstraints.NORTHWEST;
        g.fill = GridBagConstraints.HORIZONTAL;

        ButtonGroup group = new ButtonGroup();
        group.add(lostRadio);
        group.add(foundRadio);
        JPanel radios = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        radios.setOpaque(false);
        for (JRadioButton r : new JRadioButton[]{lostRadio, foundRadio}) {
            r.setFont(UIStyle.BODY_BOLD);
            r.setOpaque(false);
            r.addActionListener(e -> updateExtraField());
            radios.add(r);
            radios.add(new JLabel("     "));
        }

        description.setLineWrap(true);
        description.setWrapStyleWord(true);
        description.setFont(UIStyle.BODY);
        location.setEditable(true);   // allow places not in the list
        extraHolder.setOpaque(false);

        int row = 0;
        addRow(form, g, row++, "Report type", radios);
        addRow(form, g, row++, "Item name", name);
        addRow(form, g, row++, "Category", category);
        addRow(form, g, row++, "Description", new JScrollPane(description));
        addRow(form, g, row++, "Where?", location);
        addRow(form, g, row++, "Date (YYYY-MM-DD)", date);
        g.gridx = 0; g.gridy = row; g.weightx = 0;
        extraLabel.setFont(UIStyle.BODY_BOLD);
        form.add(extraLabel, g);
        g.gridx = 1; g.weightx = 1;
        form.add(extraHolder, g);
        row++;

        JButton submit = UIStyle.button("Submit report", UIStyle.ACCENT);
        submit.addActionListener(e -> submit());
        JButton clear = UIStyle.button("Clear form", UIStyle.TEXT_MUTED);
        clear.addActionListener(e -> clearForm());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        buttons.setOpaque(false);
        buttons.add(submit);
        buttons.add(new JLabel("  "));
        buttons.add(clear);
        g.gridx = 1; g.gridy = row;
        form.add(buttons, g);

        JPanel tips = new JPanel(new BorderLayout());
        tips.setBackground(UIStyle.PRIMARY_LIGHT);
        tips.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        JLabel t = new JLabel("<html><b>Tips for a quick recovery</b><br><br>"
                + "&bull; Mention colour, brand and any marks.<br>"
                + "&bull; Do not reveal secret details (e.g. what is inside a wallet)<br>"
                + "&nbsp;&nbsp;in a FOUND report &mdash; the owner uses them as proof.<br>"
                + "&bull; After submitting, the system shows possible matches<br>"
                + "&nbsp;&nbsp;from the opposite list automatically.</html>");
        t.setFont(UIStyle.BODY);
        tips.add(t, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(16, 0));
        center.setOpaque(false);
        center.add(form, BorderLayout.CENTER);
        center.add(tips, BorderLayout.EAST);
        card.add(center, BorderLayout.CENTER);
        add(card, BorderLayout.NORTH);
        updateExtraField();
    }

    private void addRow(JPanel p, GridBagConstraints g, int row, String label, JComponent c) {
        g.gridx = 0; g.gridy = row; g.weightx = 0;
        JLabel l = new JLabel(label);
        l.setFont(UIStyle.BODY_BOLD);
        p.add(l, g);
        g.gridx = 1; g.weightx = 1;
        c.setFont(UIStyle.BODY);
        p.add(c, g);
    }

    private void updateExtraField() {
        extraHolder.removeAll();
        if (lostRadio.isSelected()) {
            extraLabel.setText("Reward (AED, optional)");
            extraHolder.add(reward, BorderLayout.WEST);
        } else {
            extraLabel.setText("Item is kept at");
            extraHolder.add(keptAt, BorderLayout.WEST);
        }
        extraHolder.revalidate();
        extraHolder.repaint();
    }

    /** Used by the screenshot tool to show a filled-in form. */
    public void fillExample(boolean lost, String n, Category c, String desc, String loc) {
        (lost ? lostRadio : foundRadio).setSelected(true);
        updateExtraField();
        name.setText(n);
        category.setSelectedItem(c);
        description.setText(desc);
        location.setSelectedItem(loc);
        if (lost) {
            reward.setText("50");
        }
    }

    private void submit() {
        boolean lost = lostRadio.isSelected();
        String extra = lost ? reward.getText() : (String) keptAt.getSelectedItem();
        try {
            Item item = dash.getCtx().items().reportItem(dash.getUser(), lost, name.getText(),
                    (Category) category.getSelectedItem(), description.getText(),
                    String.valueOf(location.getSelectedItem()), date.getText(), extra);
            List<Item> matches = dash.getCtx().items().findPossibleMatches(item);
            Dialogs.info(this, "Report " + item.getId() + " saved successfully.");
            if (!matches.isEmpty()) {
                Dialogs.showMatches(this, item, matches, dash.userNames());
            }
            clearForm();
            dash.refreshAll();
        } catch (InvalidInputException | DatabaseException e) {
            Dialogs.error(this, e);
        }
    }

    private void clearForm() {
        name.setText("");
        description.setText("");
        reward.setText("");
        date.setText(LocalDate.now().toString());
        category.setSelectedIndex(0);
        location.setSelectedIndex(0);
    }
}
