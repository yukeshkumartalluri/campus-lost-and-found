package lostfound.gui;

import lostfound.exceptions.DatabaseException;
import lostfound.exceptions.InvalidInputException;
import lostfound.exceptions.ItemNotAvailableException;
import lostfound.model.Claim;
import lostfound.model.Item;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;

/** Dialog where a student explains why a found item belongs to them. */
public class ClaimDialog extends JDialog {

    private final BaseDashboard dash;
    private final Item item;
    private final JTextArea proof = new JTextArea(5, 40);
    private boolean submitted;

    public ClaimDialog(BaseDashboard dash, Item item) {
        super(dash, "Claim item " + item.getId(), true);
        this.dash = dash;
        this.item = item;

        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createEmptyBorder(16, 18, 10, 18));

        JLabel info = new JLabel("<html><b style='font-size:13px'>" + item.getName() + "</b> ("
                + item.getType() + ", " + item.getCategory() + ")<br>Found at: " + item.getLocation()
                + " on " + item.getDate() + "<br>" + item.getExtraDetail() + "<br><br>"
                + "<b>Proof of ownership</b> - describe something only the real owner would know<br>"
                + "(contents, marks, serial number, lock screen, etc.). Minimum 15 characters.</html>");
        info.setFont(UIStyle.BODY);
        p.add(info, BorderLayout.NORTH);

        proof.setLineWrap(true);
        proof.setWrapStyleWord(true);
        proof.setFont(UIStyle.BODY);
        JScrollPane sp = new JScrollPane(proof);
        sp.setPreferredSize(new Dimension(460, 110));
        p.add(sp, BorderLayout.CENTER);

        JButton submit = UIStyle.button("Submit claim", UIStyle.ACCENT);
        JButton cancel = UIStyle.button("Cancel", UIStyle.TEXT_MUTED);
        submit.addActionListener(e -> submit());
        cancel.addActionListener(e -> dispose());
        JPanel b = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        b.setOpaque(false);
        b.add(cancel);
        b.add(submit);
        p.add(b, BorderLayout.SOUTH);

        setContentPane(p);
        pack();
        setLocationRelativeTo(dash);
    }

    /** Lets a caller (e.g. the screenshot tool) pre-type the proof text. */
    public void setProofText(String text) {
        proof.setText(text);
    }

    private void submit() {
        try {
            Claim c = dash.getCtx().claims().submitClaim(dash.getUser(), item, proof.getText());
            submitted = true;
            Dialogs.info(this, "Claim " + c.getId() + " submitted.\n"
                    + "The security office will verify it and update its status.");
            dispose();
        } catch (ItemNotAvailableException | InvalidInputException | DatabaseException e) {
            Dialogs.error(this, e);
            if (e instanceof ItemNotAvailableException) {
                dispose();   // nothing the user can fix by editing the text
            }
        }
    }

    public boolean isSubmitted() {
        return submitted;
    }
}
