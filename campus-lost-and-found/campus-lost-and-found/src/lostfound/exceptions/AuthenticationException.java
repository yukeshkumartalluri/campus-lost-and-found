package lostfound.exceptions;

/** Thrown when login fails (unknown e-mail or wrong password). */
public class AuthenticationException extends Exception {
    public AuthenticationException(String message) {
        super(message);
    }
}
