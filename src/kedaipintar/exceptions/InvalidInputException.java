package kedaipintar.exceptions;

/**
 * Thrown when the user types something invalid (empty name, negative price, letters in a number box...).
 * Explained in the video by: Ainul
 */
public class InvalidInputException extends Exception {
    public InvalidInputException(String message) {
        super(message);
    }
}
