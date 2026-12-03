package lostfound.db;

import lostfound.exceptions.DatabaseException;

import java.io.File;

/**
 * Factory that picks the storage implementation at runtime.
 * If the SQLite JDBC driver jar is on the classpath, the database is used;
 * otherwise the app falls back to CSV files so it still runs.
 */
public final class DataStoreFactory {

    private DataStoreFactory() { }

    public static DataStore create(File dataFolder) throws DatabaseException {
        if (!dataFolder.exists() && !dataFolder.mkdirs()) {
            throw new DatabaseException("Could not create folder " + dataFolder);
        }
        boolean forceFiles = Boolean.getBoolean("lostfound.useFiles");
        if (!forceFiles && isSqliteAvailable()) {
            DataStore db = new SqliteDataStore(new File(dataFolder, "lostfound.db").getPath());
            db.initialise();
            return db;
        }
        DataStore files = new FileDataStore(dataFolder);
        files.initialise();
        return files;
    }

    private static boolean isSqliteAvailable() {
        try {
            Class.forName(SqliteDataStore.DRIVER_CLASS);
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }
}
