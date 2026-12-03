package lostfound;

import lostfound.db.DataStore;
import lostfound.db.DataStoreFactory;
import lostfound.exceptions.DatabaseException;
import lostfound.gui.AppContext;
import lostfound.gui.LoginFrame;
import lostfound.service.DemoDataSeeder;
import lostfound.util.ActivityLogger;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.Font;
import java.io.File;

/**
 * Entry point of Campus Lost & Found.
 *  1. opens the database (SQLite via JDBC, or CSV files as fallback)
 *  2. inserts demo data the first time
 *  3. shows the login window on the Swing event thread
 */
public final class Main {

    private Main() { }

    public static void main(String[] args) {
        // Data lives in a fixed folder in the user's home directory, so the app
        // finds it no matter where the jar is started from (double-click or terminal).
        File dataFolder = new File(System.getProperty("user.home"), "CampusLostFound-data");
        ActivityLogger.init(new File(dataFolder, "activity_log.txt"));
        try {
            DataStore store = DataStoreFactory.create(dataFolder);
            if (DemoDataSeeder.seedIfEmpty(store)) {
                ActivityLogger.get().log("SYSTEM", "Demo data created");
            }
            ActivityLogger.get().log("SYSTEM", "Application started using " + store.getStorageName());
            System.out.println("Storage: " + store.getStorageName());

            // close the database cleanly when the program exits
            Runtime.getRuntime().addShutdownHook(new Thread(store::close));

            AppContext ctx = new AppContext(store);
            SwingUtilities.invokeLater(() -> {
                setLookAndFeel();
                new LoginFrame(ctx).setVisible(true);
            });
        } catch (DatabaseException e) {
            JOptionPane.showMessageDialog(null, "Could not start the application:\n" + e.getMessage(),
                    "Startup error", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }

    public static void setLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
            // the default look and feel is fine
        }
        UIManager.put("swing.boldMetal", Boolean.FALSE);
        Font f = new Font("SansSerif", Font.PLAIN, 13);
        for (String key : new String[]{"Label.font", "Button.font", "ComboBox.font", "TextField.font",
                "TextArea.font", "CheckBox.font", "RadioButton.font", "TabbedPane.font",
                "OptionPane.messageFont", "List.font", "Table.font"}) {
            UIManager.put(key, f);
        }
    }
}
