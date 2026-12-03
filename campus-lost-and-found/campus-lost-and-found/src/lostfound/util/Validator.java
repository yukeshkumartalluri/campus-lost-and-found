package lostfound.util;

import lostfound.exceptions.InvalidInputException;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;

/**
 * Static helper methods that validate form input and throw
 * InvalidInputException with a clear message when something is wrong.
 */
public final class Validator {

    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    private static final Pattern PHONE = Pattern.compile("^\\+?[0-9 ]{7,15}$");

    private Validator() { }

    public static String requireText(String field, String value, int minLen, int maxLen)
            throws InvalidInputException {
        if (value == null || value.trim().isEmpty()) {
            throw new InvalidInputException(field, "cannot be empty");
        }
        String v = value.trim();
        if (v.length() < minLen) {
            throw new InvalidInputException(field, "must be at least " + minLen + " characters");
        }
        if (v.length() > maxLen) {
            throw new InvalidInputException(field, "must be at most " + maxLen + " characters");
        }
        return v;
    }

    public static String requireEmail(String value) throws InvalidInputException {
        String v = requireText("E-mail", value, 5, 80);
        if (!EMAIL.matcher(v).matches()) {
            throw new InvalidInputException("E-mail", "is not a valid e-mail address");
        }
        return v.toLowerCase();
    }

    public static String requirePhone(String value) throws InvalidInputException {
        String v = requireText("Phone", value, 7, 16);
        if (!PHONE.matcher(v).matches()) {
            throw new InvalidInputException("Phone", "must contain 7-15 digits");
        }
        return v;
    }

    public static String requirePassword(String value) throws InvalidInputException {
        if (value == null || value.length() < 6) {
            throw new InvalidInputException("Password", "must be at least 6 characters");
        }
        boolean hasDigit = value.chars().anyMatch(Character::isDigit);
        boolean hasLetter = value.chars().anyMatch(Character::isLetter);
        if (!hasDigit || !hasLetter) {
            throw new InvalidInputException("Password", "must contain letters and numbers");
        }
        return value;
    }

    /** Parses a yyyy-mm-dd date that cannot be in the future. */
    public static LocalDate requirePastDate(String value) throws InvalidInputException {
        String v = requireText("Date", value, 10, 10);
        try {
            LocalDate d = LocalDate.parse(v);
            if (d.isAfter(LocalDate.now())) {
                throw new InvalidInputException("Date", "cannot be in the future");
            }
            if (d.isBefore(LocalDate.now().minusYears(1))) {
                throw new InvalidInputException("Date", "must be within the last year");
            }
            return d;
        } catch (DateTimeParseException e) {
            throw new InvalidInputException("Date", "use the format YYYY-MM-DD");
        }
    }

    /** Parses a non-negative amount; blank means 0. */
    public static double requireAmount(String field, String value) throws InvalidInputException {
        if (value == null || value.trim().isEmpty()) {
            return 0;
        }
        try {
            double d = Double.parseDouble(value.trim());
            if (d < 0) {
                throw new InvalidInputException(field, "cannot be negative");
            }
            if (d > 10_000) {
                throw new InvalidInputException(field, "cannot exceed AED 10,000");
            }
            return d;
        } catch (NumberFormatException e) {
            throw new InvalidInputException(field, "must be a number");
        }
    }
}
