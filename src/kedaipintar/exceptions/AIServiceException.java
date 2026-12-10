package kedaipintar.exceptions;

/**
 * Thrown by AIHelper when the AI cannot be reached (no key, no internet, bad reply).
 * Explained in the video by: Tayasir
 */
public class AIServiceException extends Exception {
    public AIServiceException(String message) {
        super(message);
    }
}
