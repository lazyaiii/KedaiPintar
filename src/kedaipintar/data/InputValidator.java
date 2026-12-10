package kedaipintar.data;

import kedaipintar.exceptions.InvalidInputException;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * Turns what the user typed into numbers/dates, or throws InvalidInputException with a clear message.
 * Because of this class, typing "abc" in a price box shows a friendly pop-up instead of crashing.
 * Explained in the video by: Ainul
 */
public class InputValidator {

    /** Text must not be empty and must not contain a comma (commas split our .txt fields). */
    public static String text(String value, String field) throws InvalidInputException {
        if (value == null || value.trim().isEmpty()) {
            throw new InvalidInputException(field + " cannot be empty.");
        }
        if (value.contains(",")) {
            throw new InvalidInputException(field + " cannot contain a comma.");
        }
        return value.trim();
    }

    /** A money amount that must be more than 0. */
    public static double money(String value, String field) throws InvalidInputException {
        double d;
        try {
            d = Double.parseDouble(value.trim());
        } catch (NumberFormatException e) {
            throw new InvalidInputException(field + " must be a number, e.g. 4.50 (you typed \"" + value + "\").");
        }
        if (d <= 0) throw new InvalidInputException(field + " must be more than 0.");
        return d;
    }

    /** A whole number that must be at least min. */
    public static int wholeNumber(String value, String field, int min) throws InvalidInputException {
        int n;
        try {
            n = Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            throw new InvalidInputException(field + " must be a whole number (you typed \"" + value + "\").");
        }
        if (n < min) throw new InvalidInputException(field + " must be at least " + min + ".");
        return n;
    }

    /** A date written as yyyy-MM-dd. */
    public static LocalDate date(String value, String field) throws InvalidInputException {
        try {
            return LocalDate.parse(value.trim());
        } catch (DateTimeParseException e) {
            throw new InvalidInputException(field + " must look like 2026-12-31 (you typed \"" + value + "\").");
        }
    }
}
