package kedaipintar.exceptions;

/**
 * Thrown when a product ID or name is searched but does not exist.
 * Explained in the video by: Ainul
 */
public class ProductNotFoundException extends Exception {
    public ProductNotFoundException(String message) {
        super(message);
    }
}
