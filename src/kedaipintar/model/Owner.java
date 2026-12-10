package kedaipintar.model;

/**
 * The shop owner. Can open every screen.
 * Explained in the video by: Ainul
 */
public class Owner extends User {
    public Owner(String username, String password, String name) {
        super(username, password, name);
    }

    @Override
    public boolean canAccess(String screen) {
        return true;   // the owner can open every screen
    }

    @Override
    public String getRole() { return "OWNER"; }
}
