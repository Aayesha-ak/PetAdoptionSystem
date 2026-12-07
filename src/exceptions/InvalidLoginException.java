package exceptions;

/**
 * Custom exception thrown when login validation or user account
 * registration fails (for example, wrong credentials or duplicate username).
 */
public class InvalidLoginException extends Exception {

    public InvalidLoginException(String message) {
        super(message);
    }
}
