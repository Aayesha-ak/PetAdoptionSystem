package service;

import exceptions.InvalidLoginException;
import java.util.ArrayList;
import model.Admin;
import model.User;
import model.UserAccount;
import util.FileStorageUtil;
import util.PasswordUtil;

/**
 * AuthService handles authentication, role validation, and user registration
 * separately from Swing GUI code.
 *
 * Concepts demonstrated:
 * - ArrayList<UserAccount> storing Admin and User objects (Polymorphism)
 * - Custom Exception handling (InvalidLoginException)
 * - Method Overloading (registerUser)
 */
public class AuthService {

    // Stores both Admin and User accounts in one polymorphic ArrayList
    private final ArrayList<UserAccount> accountList;

    public AuthService() {
        this.accountList = new ArrayList<>();
        // Predefined Admin account for initial testing (password hashed in memory)
        accountList.add(new Admin(
                "ADM-01",
                "System Admin",
                "admin",
                PasswordUtil.hashPassword("admin123")
        ));
        loadUsersFromFile();
    }

    /**
     * Loads registered user accounts from users.txt while preventing duplicate IDs or usernames.
     */
    private void loadUsersFromFile() {
        ArrayList<User> loadedUsers = FileStorageUtil.loadUsers();
        for (User user : loadedUsers) {
            if (!isDuplicateUserId(user.getUserId()) && !isDuplicateUsername(user.getUsername())) {
                accountList.add(user);
            }
        }
    }

    /**
     * Validates login credentials and role selection.
     *
     * @param username entered username
     * @param password entered password
     * @param selectedRole "Admin" or "User"
     * @return matching UserAccount (Admin or User)
     * @throws InvalidLoginException if validation fails
     */
    public UserAccount login(String username, String password, String selectedRole)
            throws InvalidLoginException {

        if (username == null || username.trim().isEmpty()) {
            throw new InvalidLoginException("Username cannot be empty.");
        }
        if (password == null || password.isEmpty()) {
            throw new InvalidLoginException("Password cannot be empty.");
        }

        String cleanUsername = username.trim();

        for (UserAccount account : accountList) {
            if (account.getUsername().equalsIgnoreCase(cleanUsername)) {
                if (!account.getRole().equalsIgnoreCase(selectedRole)) {
                    throw new InvalidLoginException(
                            "This account does not have '" + selectedRole + "' role access."
                    );
                }
                if (!account.checkPassword(password)) {
                    throw new InvalidLoginException("Incorrect password. Please try again.");
                }
                return account;
            }
        }

        throw new InvalidLoginException("Account not found for username: " + cleanUsername);
    }

    /**
     * Method Overloading (1): Registers a new User object after validation.
     */
    public void registerUser(User newUser) throws InvalidLoginException {
        if (newUser == null) {
            throw new InvalidLoginException("User details cannot be empty.");
        }

        String userId = safeTrim(newUser.getUserId());
        String name = safeTrim(newUser.getName());
        String username = safeTrim(newUser.getUsername());
        String password = newUser.getPassword() == null ? "" : newUser.getPassword();
        String contact = safeTrim(newUser.getContactNumber());

        if (userId.isEmpty() || name.isEmpty() || username.isEmpty()
                || password.isEmpty() || contact.isEmpty()) {
            throw new InvalidLoginException("All fields are required to register an account.");
        }

        if (!contact.matches("\\d{7,15}")) {
            throw new InvalidLoginException("Contact number must contain 7 to 15 digits.");
        }

        if (isDuplicateUserId(userId)) {
            throw new InvalidLoginException("User ID '" + userId + "' is already registered.");
        }

        if (isDuplicateUsername(username)) {
            throw new InvalidLoginException("Username '" + username + "' is already taken.");
        }

        newUser.setUserId(userId);
        newUser.setName(name);
        newUser.setUsername(username);
        newUser.setPassword(PasswordUtil.hashPassword(password));
        newUser.setContactNumber(contact);

        accountList.add(newUser);
        FileStorageUtil.saveUsers(accountList);
    }

    /**
     * Method Overloading (2): Registers a new User from individual field values.
     */
    public User registerUser(String userId, String name, String username,
            String password, String contactNumber) throws InvalidLoginException {
        User user = new User(userId, name, username, password, contactNumber);
        registerUser(user);
        return user;
    }

    public boolean isDuplicateUserId(String userId) {
        for (UserAccount account : accountList) {
            if (account instanceof User) {
                User user = (User) account;
                if (user.getUserId().equalsIgnoreCase(userId)) {
                    return true;
                }
            }
        }
        return false;
    }

    public boolean isDuplicateUsername(String username) {
        for (UserAccount account : accountList) {
            if (account.getUsername().equalsIgnoreCase(username)) {
                return true;
            }
        }
        return false;
    }

    public String suggestNextUserId() {
        String candidate = User.generateNextUserId();
        while (isDuplicateUserId(candidate)) {
            candidate = User.generateNextUserId();
        }
        return candidate;
    }

    public int getTotalAccountsCount() {
        return accountList.size();
    }

    private String safeTrim(String text) {
        return text == null ? "" : text.trim();
    }
}
