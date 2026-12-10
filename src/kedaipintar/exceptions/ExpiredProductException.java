package kedaipintar.exceptions;

/**
 * Thrown when someone tries to sell a perishable item that has expired.
 * Explained in the video by: Ainul
 */
public class ExpiredProductException extends Exception {
    public ExpiredProductException(String message) {
        super(message);
    }
}
