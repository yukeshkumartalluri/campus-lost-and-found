package lostfound.exceptions;

/**
 * Thrown when someone registers with an e-mail that already exists.
 * This one is UNCHECKED (extends RuntimeException) to contrast with
 * the checked exceptions in this package.
 */
public class DuplicateUserException extends RuntimeException {
    public DuplicateUserException(String email) {
        super("An account with e-mail " + email + " already exists.");
    }
}
