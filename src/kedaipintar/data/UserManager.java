package kedaipintar.data;

import kedaipintar.exceptions.InvalidInputException;
import kedaipintar.exceptions.LoginFailedException;
import kedaipintar.model.User;

/**
 * All user accounts (plain array + counter) and the login rule:
 * 3 wrong tries in a row -> locked until the program is restarted.
 * Explained in the video by: Ainul
 */
public class UserManager {
    public static final int MAX_USERS = 50;
    public static final int MAX_TRIES = 3;

    private User[] users = new User[MAX_USERS];
    private int userCount = 0;
    private int failedTries = 0;

    /** Username must be unique and not empty. */
    public void addUser(User u) throws InvalidInputException {
        if (u.getUsername() == null || u.getUsername().trim().isEmpty()) {
            throw new InvalidInputException("Username cannot be empty.");
        }
        for (int i = 0; i < userCount; i++) {
            if (users[i].getUsername().equalsIgnoreCase(u.getUsername())) {
                throw new InvalidInputException("Username " + u.getUsername() + " already exists.");
            }
        }
        if (userCount >= MAX_USERS) throw new InvalidInputException("Too many users.");
        users[userCount] = u;
        userCount++;
    }

    /** Returns the matching User if username + password are right, otherwise throws LoginFailedException. */
    public User login(String username, String password) throws LoginFailedException {
        if (failedTries >= MAX_TRIES) {
            throw new LoginFailedException("Locked: too many wrong tries. Restart the app to try again.");
        }
        for (int i = 0; i < userCount; i++) {
            if (users[i].getUsername().equalsIgnoreCase(username) && users[i].checkPassword(password)) {
                failedTries = 0;            // success resets the counter
                return users[i];
            }
        }
        failedTries++;
        int left = MAX_TRIES - failedTries;
        if (left == 0) {
            throw new LoginFailedException("Wrong username or password. The login is now LOCKED.");
        }
        throw new LoginFailedException("Wrong username or password (" + left + " tr" + (left == 1 ? "y" : "ies") + " left).");
    }

    public User[] getAll() {
        User[] copy = new User[userCount];
        for (int i = 0; i < userCount; i++) copy[i] = users[i];
        return copy;
    }

    public int getCount() { return userCount; }
}
