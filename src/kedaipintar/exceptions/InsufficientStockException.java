package kedaipintar.exceptions;

/**
 * Thrown when a sale asks for more units than are in stock.
 * Explained in the video by: Ainul
 */
public class InsufficientStockException extends Exception {
    public InsufficientStockException(String message) {
        super(message);
    }
}
