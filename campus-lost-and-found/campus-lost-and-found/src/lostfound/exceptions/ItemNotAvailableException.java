package lostfound.exceptions;

/**
 * Thrown when a student tries to claim an item that is already returned,
 * already has their claim, is a "lost" report, or was reported by themselves.
 */
public class ItemNotAvailableException extends Exception {
    public ItemNotAvailableException(String message) {
        super(message);
    }
}
