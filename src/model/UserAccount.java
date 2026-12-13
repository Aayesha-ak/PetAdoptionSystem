package model;

import util.PasswordUtil;

/**
 * Abstract base class representing a system account (Admin or User).
 *
 * Concepts demonstrated:
 * - Abstraction (abstract class with abstract getRole and getDashboardTitle)
 * - Encapsulation (private fields with getters and setters)
 */
public abstract class UserAccount {

    private String name;
    private String username;
    private String password;

    public UserAccount(String name, String username, String password) {
        this.name = name;
        this.username = username;
        this.password = password;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    /**
     * Checks whether the entered password matches this account's stored password or hash.
     */
    public boolean checkPassword(String inputPassword) {
        return PasswordUtil.verifyPassword(inputPassword, password);
    }

    /**
     * Returns the role name ("Admin" or "User").
     */
    public abstract String getRole();

    /**
     * Returns the dashboard title shown after login.
     */
    public abstract String getDashboardTitle();
}
