package lostfound.gui;

import lostfound.exceptions.DatabaseException;
import lostfound.model.Claim;
import lostfound.model.Item;
import lostfound.model.ItemStatus;
import lostfound.util.ActivityLogger;
import lostfound.util.ReportExporter;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingWorker;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.File;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.ExecutionException;

/** Admin home tab: statistics cards, category chart, activity log, export buttons. */
public class AdminOverviewPanel extends JPanel implements Refreshable {

    private final BaseDashboard dash;
    private final JPanel cards = new JPanel(new GridLayout(1, 6, 10, 0));
    private final CategoryChartPanel chart = new CategoryChartPanel();
    private final JTextArea log = new JTextArea();

    public AdminOverviewPanel(BaseDashboard dash) {
        this.dash = dash;
        setLayout(new BorderLayout(10, 10));
        setBackground(UIStyle.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        cards.setOpaque(false);
        add(cards, BorderLayout.NORTH);

        JPanel chartCard = UIStyle.card();
        chartCard.add(UIStyle.heading("Reports by category"), BorderLayout.NORTH);
        chartCard.add(chart, BorderLayout.CENTER);

        JPanel logCard = UIStyle.card();
        logCard.add(UIStyle.heading("Recent activity (data/activity_log.txt)"), BorderLayout.NORTH);
        log.setEditable(false);
        log.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
        logCard.add(new JScrollPane(log), BorderLayout.CENTER);

        JPanel middle = new JPanel(new GridLayout(1, 2, 10, 0));
        middle.setOpaque(false);
        middle.add(chartCard);
        middle.add(logCard);
        add(middle, BorderLayout.CENTER);

        JPanel exportBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        exportBar.setBackground(Color.WHITE);
        exportBar.setBorder(UIStyle.cardBorder());
        exportBar.add(UIStyle.heading("Export reports:"));
        JButton txt = UIStyle.button("All items (.txt)", UIStyle.PRIMARY);
        JButton csv = UIStyle.button("All items (.csv)", UIStyle.PRIMARY);
        JButton claims = UIStyle.button("Claims (.csv)", UIStyle.PRIMARY);
        txt.addActionListener(e -> export("txt"));
        csv.addActionListener(e -> export("csv"));
        claims.addActionListener(e -> export("claims"));
        exportBar.add(txt);
        exportBar.add(csv);
        exportBar.add(claims);
        add(exportBar, BorderLayout.SOUTH);
    }

    @Override
    public void refresh() {
        try {
            List<Item> items = dash.getCtx().items().search(null, null, null, null);
            long openLost = items.stream()
                    .filter(i -> i.getType().equals("LOST") && i.getStatus() != ItemStatus.RETURNED).count();
            long openFound = items.stream()
                    .filter(i -> i.getType().equals("FOUND") && i.getStatus() != ItemStatus.RETURNED).count();
            long returned = items.stream().filter(i -> i.getStatus() == ItemStatus.RETURNED).count();
            long pending = dash.getCtx().claims().countPending();
            int users = dash.getCtx().auth().getAllUsers().size();

            cards.removeAll();
            cards.add(UIStyle.statCard("Total reports", String.valueOf(items.size()), UIStyle.PRIMARY));
            cards.add(UIStyle.statCard("Open LOST reports", String.valueOf(openLost), UIStyle.DANGER));
            cards.add(UIStyle.statCard("Open FOUND items", String.valueOf(openFound), UIStyle.ACCENT));
            cards.add(UIStyle.statCard("Claims to verify", String.valueOf(pending), UIStyle.WARNING));
            cards.add(UIStyle.statCard("Items returned", String.valueOf(returned), UIStyle.SUCCESS));
            cards.add(UIStyle.statCard("Registered users", String.valueOf(users), UIStyle.TEXT_MUTED));
            cards.revalidate();
            cards.repaint();

            chart.setData(dash.getCtx().items().countByCategory());
            log.setText(String.join("\n", ActivityLogger.get().readLast(60)));
            log.setCaretPosition(log.getDocument().getLength());
        } catch (DatabaseException e) {
            Dialogs.error(this, e);
        }
    }

    /**
     * Writes the report on a background thread (SwingWorker) so the
     * window never freezes, then shows the result on the GUI thread.
     */
    private void export(String kind) {
        File folder = new File("reports");
        dash.setStatus("Exporting report...");
        SwingWorker<File, Void> worker = new SwingWorker<File, Void>() {
            @Override
            protected File doInBackground() throws Exception {
                if (!folder.exists() && !folder.mkdirs()) {
                    throw new java.io.IOException("Cannot create folder " + folder.getAbsolutePath());
                }
                String stamp = LocalDate.now().toString();
                if ("claims".equals(kind)) {
                    List<Claim> claims = dash.getCtx().claims().getAllClaims();
                    File f = new File(folder, "claims_" + stamp + ".csv");
                    ReportExporter.exportCsv(f, new String[]{"Claim ID", "Item ID", "Claimant ID",
                            "Proof", "Status", "Date", "Admin remark"}, claims);
                    return f;
                }
                List<Item> items = dash.getCtx().items().search(null, null, null, null);
                if ("txt".equals(kind)) {
                    File f = new File(folder, "items_report_" + stamp + ".txt");
                    ReportExporter.exportText(f, "All item reports", items);
                    return f;
                }
                File f = new File(folder, "items_" + stamp + ".csv");
                ReportExporter.exportCsv(f, new String[]{"ID", "Type", "Name", "Category",
                        "Description", "Location", "Date", "Status", "Extra"}, items);
                return f;
            }

            @Override
            protected void done() {
                try {
                    File f = get();
                    ActivityLogger.get().log(dash.getUser().getEmail(), "Exported " + f.getName());
                    dash.setStatus("Saved " + f.getAbsolutePath());
                    Dialogs.info(AdminOverviewPanel.this, "Report saved to:\n" + f.getAbsolutePath());
                    refresh();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    Dialogs.error(AdminOverviewPanel.this,
                            new Exception("Export failed: " + e.getCause().getMessage(), e.getCause()));
                }
            }
        };
        worker.execute();
    }
}
