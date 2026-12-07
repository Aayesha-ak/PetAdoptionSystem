package model;

/**
 * Admin represents an administrator account with access to
 * Pet Registration and full Pet Search.
 *
 * Demonstrates Inheritance and Method Overriding from UserAccount.
 */
public class Admin extends UserAccount {

    private String adminId;

    public Admin(String adminId, String name, String username, String password) {
        super(name, username, password);
        this.adminId = adminId;
    }

    public String getAdminId() {
        return adminId;
    }

    @Override
    public String getRole() {
        return "Admin";
    }

    @Override
    public String getDashboardTitle() {
        return "Admin Dashboard";
    }
}
