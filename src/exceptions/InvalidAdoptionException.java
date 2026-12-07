package exceptions;

/**
 * Custom exception thrown when an adoption request or approval/rejection
 * fails business validation (e.g., duplicate pending request, invalid age,
 * unauthorized role, or processing an already-decided request).
 */
public class InvalidAdoptionException extends Exception {

    public InvalidAdoptionException(String message) {
        super(message);
    }
}
