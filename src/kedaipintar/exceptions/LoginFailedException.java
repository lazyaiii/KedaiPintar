package kedaipintar.exceptions;

/**
 * Thrown when the username/password is wrong or the account is locked after 3 tries.
 * Explained in the video by: Ainul
 */
public class LoginFailedException extends Exception {
    public LoginFailedException(String message) {
        super(message);
    }
}
