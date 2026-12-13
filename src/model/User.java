package model;

/**
 * User represents a regular adopter/user account registered in the system.
 *
 * Demonstrates Inheritance, Encapsulation, Constructor Overloading,
 * Static counter, and Method Overriding.
 */
public class User extends UserAccount {

    private static int userCounter = 100;
    public static final String USER_ID_PREFIX = "USR-";

    private String userId;
    private String contactNumber;

    /**
     * Updates the static user ID counter when loading users from file
     * so suggested IDs remain unique across restarts.
     */
    public static void syncCounterFromId(String existingUserId) {
        if (existingUserId != null && existingUserId.toUpperCase().startsWith(USER_ID_PREFIX)) {
            try {
                int numericId = Integer.parseInt(
                        existingUserId.substring(USER_ID_PREFIX.length()).trim()
                );
                if (numericId > userCounter) {
                    userCounter = numericId;
                }
            } catch (NumberFormatException ignored) {
                // Ignore custom/non-numeric IDs
            }
        }
    }

    /**
     * Generates a suggested User ID (e.g., USR-101).
     */
    public static String generateNextUserId() {
        userCounter++;
        return USER_ID_PREFIX + userCounter;
    }

    /**
     * Constructor 1: Registers a User with an explicit User ID.
     */
    public User(String userId, String name, String username, String password, String contactNumber) {
        super(name, username, password);
        this.userId = userId;
        this.contactNumber = contactNumber;
    }

    /**
     * Constructor 2 (Constructor Overloading): Auto-generates a User ID.
     */
    public User(String name, String username, String password, String contactNumber) {
        this(generateNextUserId(), name, username, password, contactNumber);
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public void setContactNumber(String contactNumber) {
        this.contactNumber = contactNumber;
    }

    @Override
    public String getRole() {
        return "User";
    }

    @Override
    public String getDashboardTitle() {
        return "User Dashboard";
    }
}
