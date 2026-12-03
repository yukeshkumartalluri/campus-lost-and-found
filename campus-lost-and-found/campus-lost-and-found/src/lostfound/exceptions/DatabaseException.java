package lostfound.exceptions;

/**
 * Wraps SQLException / IOException so the GUI does not depend on
 * the storage technology (exception chaining via the cause).
 */
public class DatabaseException extends Exception {
    public DatabaseException(String message, Throwable cause) {
        super(message, cause);
    }

    public DatabaseException(String message) {
        super(message);
    }
}
