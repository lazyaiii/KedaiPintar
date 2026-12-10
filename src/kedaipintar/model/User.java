package kedaipintar.model;

/**
 * Abstract parent of every person who can log in.
 * Subclasses: Owner, Cashier. They override canAccess() and getRole()
 * -> this is our USER inheritance hierarchy (polymorphism example #2).
 * Explained in the video by: Ainul
 */
public abstract class User {
    protected String username;
    protected String password;
    protected String name;

    public User(String username, String password, String name) {
        this.username = username;
        this.password = password;
        this.name = name;
    }

    /** Returns true if this user is allowed to open the given screen (see Screens). */
    public abstract boolean canAccess(String screen);

    /** "OWNER" or "CASHIER" - also the first word of the line in users.txt. */
    public abstract String getRole();

    /** true if the typed password matches. */
    public boolean checkPassword(String typed) {
        return password.equals(typed);
    }

    /** One line for users.txt, e.g. OWNER,aina,pass123,Aina */
    public String toFileLine() {
        return getRole() + "," + username + "," + password + "," + name;
    }

    public String getUsername() { return username; }
    public String getName() { return name; }
}
