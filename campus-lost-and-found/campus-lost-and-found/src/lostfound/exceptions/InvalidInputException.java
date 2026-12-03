package lostfound.exceptions;

/** Thrown when a form field contains invalid data. */
public class InvalidInputException extends Exception {
    private final String field;

    public InvalidInputException(String field, String message) {
        super(field + ": " + message);
        this.field = field;
    }

    public String getField() {
        return field;
    }
}
